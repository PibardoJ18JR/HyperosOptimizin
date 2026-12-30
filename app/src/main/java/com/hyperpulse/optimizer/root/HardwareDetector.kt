package com.hyperpulse.optimizer.root

import android.os.Build

enum class SocVendor { MEDIATEK, QUALCOMM, UNKNOWN }

data class DeviceInfo(
    val model: String,
    val platform: String,
    val socVendor: SocVendor,
    val kernelVersion: String,
    val securityPatch: String,
    val totalRamMb: Long,
    val freeRamMb: Long,
    val batteryTempC: Double?
)

object HardwareDetector {

    fun detect(): DeviceInfo {
        val platform = Build.BOARD.ifBlank { getProp("ro.board.platform") }
        val socVendor = when {
            platform.contains("mt", ignoreCase = true) -> SocVendor.MEDIATEK
            platform.contains("sm", ignoreCase = true) || platform.contains("qcom", ignoreCase = true) -> SocVendor.QUALCOMM
            else -> SocVendor.UNKNOWN
        }

        val kernelVersion = RootManager.run("uname -r").out.firstOrNull() ?: "desconocido"
        val meminfo = RootManager.run("cat /proc/meminfo").out
        val totalKb = meminfo.firstOrNull { it.startsWith("MemTotal") }
            ?.filter { it.isDigit() }?.toLongOrNull() ?: 0L
        val freeKb = meminfo.firstOrNull { it.startsWith("MemAvailable") }
            ?.filter { it.isDigit() }?.toLongOrNull() ?: 0L

        val tempRaw = RootManager.readFile("/sys/class/power_supply/battery/temp")?.toDoubleOrNull()
        val batteryTemp = tempRaw?.let { it / 10.0 } // la mayoría de kernels reportan en décimas de °C

        return DeviceInfo(
            model = Build.MODEL,
            platform = platform,
            socVendor = socVendor,
            kernelVersion = kernelVersion,
            securityPatch = getProp("ro.build.version.security_patch"),
            totalRamMb = totalKb / 1024,
            freeRamMb = freeKb / 1024,
            batteryTempC = batteryTemp
        )
    }

    private fun getProp(key: String): String =
        RootManager.run("getprop $key").out.firstOrNull()?.trim() ?: "N/D"
}
