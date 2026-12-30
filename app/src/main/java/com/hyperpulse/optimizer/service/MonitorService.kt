package com.hyperpulse.optimizer.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.hyperpulse.optimizer.R
import com.hyperpulse.optimizer.optimization.OptimizationPresets
import com.hyperpulse.optimizer.root.HardwareDetector
import com.hyperpulse.optimizer.root.RootManager
import com.hyperpulse.optimizer.root.SocVendor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Servicio en primer plano que:
 *  1. Reaplica 120Hz si HyperOS lo baja al detectar ciertos gestos.
 *  2. Muestra RAM libre y temperatura en la notificación persistente.
 *  3. Expone botones rápidos: Limpiar / Juegos / Día, vía PendingIntents.
 */
class MonitorService : Service() {

    companion object {
        const val CHANNEL_ID = "hyperpulse_monitor"
        const val NOTIFICATION_ID = 1001
        const val ACTION_CLEAN = "com.hyperpulse.optimizer.ACTION_CLEAN"
        const val ACTION_GAMING = "com.hyperpulse.optimizer.ACTION_GAMING"
        const val ACTION_DAILY = "com.hyperpulse.optimizer.ACTION_DAILY"
    }

    private val scope = CoroutineScope(Dispatchers.IO + Job())

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Monitoreando...", "Iniciando"))
        startMonitorLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CLEAN -> scope.launch { RootManager.runBatch(OptimizationPresets.quickRamClean().flatMap { it.commands }) }
            ACTION_GAMING -> scope.launch {
                val soc = HardwareDetector.detect().socVendor
                RootManager.runBatch(OptimizationPresets.gamingMode(soc, emptyList()).flatMap { it.commands })
            }
            ACTION_DAILY -> scope.launch {
                val soc = HardwareDetector.detect().socVendor
                RootManager.runBatch(OptimizationPresets.dailyMode(soc).flatMap { it.commands })
            }
        }
        return START_STICKY
    }

    private fun startMonitorLoop() {
        scope.launch {
            while (true) {
                val info = HardwareDetector.detect()

                // Reafirma 120Hz si HyperOS lo bajó (p. ej. al abrir el cajón de apps).
                RootManager.run("settings get system peak_refresh_rate").out.firstOrNull()?.let { current ->
                    if (current.trim() != "120.0") {
                        RootManager.run("settings put system peak_refresh_rate 120.0")
                    }
                }

                val temp = info.batteryTempC?.let { "%.1f°C".format(it) } ?: "N/D"
                updateNotification("RAM libre: ${info.freeRamMb} MB · Temp: $temp")

                delay(15_000) // cada 15s; ajustar según consumo de batería deseado
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Monitor HyperPulse", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        fun actionIntent(action: String) = PendingIntent.getService(
            this, action.hashCode(),
            Intent(this, MonitorService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setOngoing(true)
            .addAction(0, "Limpiar", actionIntent(ACTION_CLEAN))
            .addAction(0, "Juegos", actionIntent(ACTION_GAMING))
            .addAction(0, "Día", actionIntent(ACTION_DAILY))
            .build()
    }

    private fun updateNotification(text: String) {
        val notification = buildNotification("HyperPulse activo", text)
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.coroutineContext[Job]?.cancel()
        super.onDestroy()
    }
}

fun Context.startMonitorService() {
    val intent = Intent(this, MonitorService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
}
