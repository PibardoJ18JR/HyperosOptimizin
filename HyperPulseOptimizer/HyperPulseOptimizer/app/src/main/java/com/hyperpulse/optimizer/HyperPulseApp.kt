package com.hyperpulse.optimizer

import android.app.Application
import com.topjohnwu.superuser.Shell

/**
 * Configuración global de libsu. Esto crea un "builder" por defecto que
 * se usa en toda la app para abrir UNA sola sesión su persistente,
 * en vez de invocar `su -c` por separado en cada comando.
 */
class HyperPulseApp : Application() {
    companion object {
        init {
            Shell.enableVerboseLogging = false
            Shell.setDefaultBuilder(
                Shell.Builder.create()
                    .setFlags(Shell.FLAG_REDIRECT_STDERR)
                    .setTimeout(15)
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        // Dispara la solicitud de root al arrancar la app (no bloqueante).
        Shell.getShell { /* sesión lista, se reutiliza en toda la app */ }
    }
}
