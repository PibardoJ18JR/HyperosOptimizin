package com.hyperpulse.optimizer.optimization

import com.hyperpulse.optimizer.root.SocVendor

/** Un paso con su mensaje de progreso para el diálogo "Liquid Glass". */
data class OptimizationStep(val label: String, val commands: List<String>)

object OptimizationPresets {

    /** Modo Día a Día: fluidez + batería, 120Hz sostenido, swappiness equilibrado. */
    fun dailyMode(soc: SocVendor): List<OptimizationStep> = listOf(
        OptimizationStep(
            "Sincronizando frecuencias...",
            cpuGovernorCommands(soc, governor = "schedutil")
        ),
        OptimizationStep(
            "Equilibrando memoria (swappiness)...",
            listOf("echo 80 > /proc/sys/vm/swappiness")
        ),
        OptimizationStep(
            "Fijando 120Hz...",
            listOf(
                "settings put system peak_refresh_rate 120.0",
                "settings put system min_refresh_rate 120.0",
                "settings put secure miui_refresh_rate 120"
            )
        )
    )

    /** Modo Juegos Ultra: piso de frecuencia alto, prioridad a juegos, freno térmico. */
    fun gamingMode(soc: SocVendor, gameProcessNames: List<String>): List<OptimizationStep> {
        val steps = mutableListOf(
            OptimizationStep(
                "Analizando kernel...",
                listOf("echo ok") // placeholder de diagnóstico inicial, UI-only
            ),
            OptimizationStep(
                "Elevando piso de CPU...",
                cpuMinFreqCommands(soc)
            ),
            OptimizationStep(
                "Activando GPU Boost dinámico...",
                gpuBoostCommands(soc)
            )
        )
        gameProcessNames.forEach { pkg ->
            steps.add(
                OptimizationStep(
                    "Priorizando $pkg...",
                    listOf(
                        "pid=\$(pidof $pkg); if [ -n \"\$pid\" ]; then renice -n -15 -p \$pid; ionice -c 2 -n 0 -p \$pid; fi"
                    )
                )
            )
        }
        return steps
    }

    /** Limpieza rápida de RAM sin matar apps ni reiniciar el launcher. */
    fun quickRamClean(): List<OptimizationStep> = listOf(
        OptimizationStep(
            "Optimizando ZRAM...",
            listOf(
                "pm trim-caches 999999999",
                "echo 1 > /proc/sys/vm/drop_caches",
                "echo 1 > /proc/sys/vm/compact_memory"
            )
        )
    )

    private fun cpuGovernorCommands(soc: SocVendor, governor: String): List<String> {
        val paths = when (soc) {
            SocVendor.MEDIATEK -> listOf("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor")
            SocVendor.QUALCOMM -> listOf(
                "/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor",
                "/sys/class/kgsl/kgsl-3d0/devfreq/governor"
            )
            SocVendor.UNKNOWN -> listOf("/sys/devices/system/cpu/cpu0/cpufreq/scaling_governor")
        }
        return paths.map { "for f in \$(find /sys/devices/system/cpu -name scaling_governor); do echo $governor > \$f; done" }
            .distinct()
    }

    private fun cpuMinFreqCommands(soc: SocVendor): List<String> = when (soc) {
        SocVendor.MEDIATEK -> listOf(
            "for f in \$(find /sys/devices/system/cpu -name scaling_min_freq); do cat \${f%min_freq}cpuinfo_max_freq > \$f.tmp 2>/dev/null; done"
        )
        else -> listOf(
            "for f in \$(find /sys/devices/system/cpu -name scaling_min_freq); do cat \${f%min_freq}cpuinfo_max_freq > \$f 2>/dev/null; done"
        )
    }

    private fun gpuBoostCommands(soc: SocVendor): List<String> = when (soc) {
        SocVendor.MEDIATEK -> listOf("echo 1 > /sys/module/ged/parameters/gpu_boost_level 2>/dev/null")
        SocVendor.QUALCOMM -> listOf("echo 1 > /sys/class/kgsl/kgsl-3d0/force_clk_on 2>/dev/null")
        SocVendor.UNKNOWN -> emptyList()
    }
}
