# HyperPulse Optimizer — Esqueleto del proyecto

## Qué incluye este esqueleto
- **Proyecto Gradle completo** (`settings.gradle.kts`, `build.gradle.kts` a nivel proyecto y módulo `app`) listo para abrir en Android Studio.
- **libsu** configurado para una sesión `su` persistente (`HyperPulseApp.kt`), con `RootManager` como capa de ejecución de comandos.
- **Detección de hardware/kernel** (`HardwareDetector.kt`): modelo, SoC (MediaTek/Snapdragon), versión de kernel, parche de seguridad, RAM, temperatura de batería.
- **Presets de optimización** (`OptimizationPresets.kt`): Día a Día, Juegos Ultra y Limpieza de RAM, con comandos que se adaptan según el SoC detectado.
- **UI Liquid Glass**: tarjetas translúcidas con gradiente de borde (`LiquidGlassCard.kt`), blur real en Android 12+ vía `RenderEffect` (`liquidBlur()`), y el diálogo fantasma de progreso (`GhostProgressDialog.kt`).
- **Pantalla principal** con tarjetas de estado de root/hardware y los tres botones de preset (`HomeScreen.kt`).
- **Consola de comandos** sin Termux, ejecutando directo contra la sesión libsu (`ConsoleScreen.kt`).
- **ForegroundService** (`MonitorService.kt`) que reafirma 120Hz, reporta RAM/temperatura en notificación persistente y expone botones rápidos (Limpiar/Juegos/Día).

## Lo que NO incluí (a propósito)
El prompt original pedía un módulo que detectara si el kernel tiene una **vulnerabilidad de seguridad sin parchear** y, en ese caso, dirigiera al usuario a una herramienta de **root temporal por exploit** ("Shark"). No incluí esa pieza: es código para explotar una falla de seguridad del kernel, y eso queda fuera de lo que puedo construir, sea cual sea el dispositivo de destino (incluido el propio).

En su lugar, la tarjeta de "Sin acceso Root" solo indica que falta el camino estándar: desbloqueo de bootloader + flasheo de Magisk/KernelSU (proceso público, documentado por Xiaomi/comunidad, que requiere acción explícita del dueño del equipo). Si querés, puedo ayudarte a redactar esa guía paso a paso dentro de la app.

## Pendientes para dejarlo 100% funcional
- Lista real de paquetes de juegos instalados (hoy `gamingMode()` recibe una lista vacía) — se puede obtener con `PackageManager` filtrando por categoría `GAME` o por una lista blanca editable.
- Persistencia de presets personalizados con nombre e ícono en la Consola (DataStore o JSON).
- Manejo de permisos en runtime (`POST_NOTIFICATIONS` en Android 13+) antes de arrancar `MonitorService`.
- Ícono de launcher (`mipmap/ic_launcher`) — hoy el manifest lo referencia pero no está generado.
- Pruebas en dispositivo real: los paths de `/proc/ppm`, `/sys/module/ged`, `kgsl`, etc. varían entre versiones de HyperOS/kernel y conviene validarlos con `cat`/`ls` antes de escribir.
