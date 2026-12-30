package com.hyperpulse.optimizer.root

import com.topjohnwu.superuser.Shell

enum class RootManagerType { MAGISK, KERNELSU, APATCH, UNKNOWN_ROOT, NONE }

data class RootStatus(
    val hasRoot: Boolean,
    val manager: RootManagerType,
    val version: String?
)

/**
 * Capa fina sobre libsu. Todas las ejecuciones pasan por la sesión
 * persistente configurada en HyperPulseApp — nunca se lanza un `su`
 * nuevo por cada llamada.
 */
object RootManager {

    fun checkRootStatus(): RootStatus {
        if (!Shell.getShell().isRoot) {
            return RootStatus(false, RootManagerType.NONE, null)
        }

        // Magisk expone su versión vía `magisk -v`; KernelSU vía `ksud -V`;
        // APatch vía `apd -V`. Si ninguno responde, root existe pero el
        // gestor es desconocido (ej. un su binario suelto).
        run("magisk -v").let { if (it.isSuccess) return RootStatus(true, RootManagerType.MAGISK, it.out.firstOrNull()) }
        run("ksud -V").let { if (it.isSuccess) return RootStatus(true, RootManagerType.KERNELSU, it.out.firstOrNull()) }
        run("apd -V").let { if (it.isSuccess) return RootStatus(true, RootManagerType.APATCH, it.out.firstOrNull()) }

        return RootStatus(true, RootManagerType.UNKNOWN_ROOT, null)
    }

    /** Ejecuta un comando único y devuelve el resultado (síncrono, llamar fuera del hilo UI). */
    fun run(cmd: String): Shell.Result = Shell.cmd(cmd).exec()

    /** Ejecuta varios comandos en una sola invocación de shell (más eficiente). */
    fun runBatch(cmds: List<String>): Shell.Result = Shell.cmd(*cmds.toTypedArray()).exec()

    fun readFile(path: String): String? =
        run("cat $path 2>/dev/null").out.firstOrNull()?.trim()
}
