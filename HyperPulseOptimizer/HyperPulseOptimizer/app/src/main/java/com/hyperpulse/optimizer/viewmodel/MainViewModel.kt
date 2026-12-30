package com.hyperpulse.optimizer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperpulse.optimizer.optimization.OptimizationPresets
import com.hyperpulse.optimizer.optimization.OptimizationStep
import com.hyperpulse.optimizer.root.DeviceInfo
import com.hyperpulse.optimizer.root.HardwareDetector
import com.hyperpulse.optimizer.root.RootManager
import com.hyperpulse.optimizer.root.RootStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OptimizationProgress(
    val running: Boolean = false,
    val percent: Int = 0,
    val statusText: String = "",
    val resultText: String? = null
)

class MainViewModel : ViewModel() {

    private val _rootStatus = MutableStateFlow<RootStatus?>(null)
    val rootStatus: StateFlow<RootStatus?> = _rootStatus.asStateFlow()

    private val _deviceInfo = MutableStateFlow<DeviceInfo?>(null)
    val deviceInfo: StateFlow<DeviceInfo?> = _deviceInfo.asStateFlow()

    private val _progress = MutableStateFlow(OptimizationProgress())
    val progress: StateFlow<OptimizationProgress> = _progress.asStateFlow()

    private val _consoleOutput = MutableStateFlow("")
    val consoleOutput: StateFlow<String> = _consoleOutput.asStateFlow()

    init {
        refreshDiagnostics()
    }

    fun refreshDiagnostics() {
        viewModelScope.launch(Dispatchers.IO) {
            val status = RootManager.checkRootStatus()
            _rootStatus.value = status
            if (status.hasRoot) {
                _deviceInfo.value = HardwareDetector.detect()
            }
        }
    }

    fun runPreset(steps: List<OptimizationStep>, onDone: (freedMb: Long?) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            _progress.value = OptimizationProgress(running = true, percent = 0, statusText = "Iniciando...")
            val stepPercent = 100 / steps.size.coerceAtLeast(1)
            var freedBefore = _deviceInfo.value?.freeRamMb

            steps.forEachIndexed { index, step ->
                _progress.value = _progress.value.copy(
                    percent = (index * stepPercent),
                    statusText = step.label
                )
                RootManager.runBatch(step.commands)
            }

            val freedAfter = withContext(Dispatchers.IO) { HardwareDetector.detect().freeRamMb }
            val freedMb = if (freedBefore != null) (freedAfter - freedBefore) else null

            _progress.value = OptimizationProgress(
                running = false,
                percent = 100,
                statusText = "Completado",
                resultText = freedMb?.let { "Liberados ${it.coerceAtLeast(0)} MB" }
            )
            refreshDiagnostics()
            onDone(freedMb)
        }
    }

    fun dismissProgress() {
        _progress.value = OptimizationProgress()
    }

    fun runCustomCommand(command: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = RootManager.run(command)
            val output = (result.out + result.err).joinToString("\n")
            _consoleOutput.value = output.ifBlank { "(sin salida)" }
        }
    }
}
