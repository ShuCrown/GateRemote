package com.example.gateremote.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfig
import com.example.gateremote.core.GateEvent
import com.example.gateremote.core.GateResult
import com.example.gateremote.core.GateStatus
import com.example.gateremote.data.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val config: GateConfig = GateConfig(),
    val status: GateStatus = GateStatus.Unknown,
    val logs: List<GateEvent> = emptyList(),
    val message: String = "",
    val busy: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container = AppContainer(application)

    private val _uiState = MutableStateFlow(MainUiState(config = container.preferences.current()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(logs = container.logStore.all()) }
        observeCurrentChannel()
    }

    /** 切换通道时重新订阅该通道的事件流，避免残留上一个通道的事件。 */
    private fun observeCurrentChannel() {
        viewModelScope.launch {
            container.controller(_uiState.value.config.channel).observeEvents().collect { event ->
                container.logStore.add(event)
                _uiState.update { it.copy(logs = container.logStore.all()) }
            }
        }
    }

    fun selectChannel(channel: Channel) {
        val next = _uiState.value.config.copy(channel = channel)
        container.preferences.save(next)
        _uiState.update { it.copy(config = next, status = GateStatus.Unknown, message = "已切换到：${channel.label}") }
        observeCurrentChannel()
    }

    fun updateConfig(transform: (GateConfig) -> GateConfig) {
        val next = transform(_uiState.value.config)
        container.preferences.save(next)
        _uiState.update { it.copy(config = next) }
    }

    /** 开闸前置鉴权：PIN 不正确直接拒绝，不调用任何通道。 */
    fun openGate(reason: String, pin: String): Boolean {
        if (!container.preferences.verifyPin(pin)) {
            _uiState.update { it.copy(message = "PIN 校验失败，未下发开闸指令") }
            return false
        }
        val channel = _uiState.value.config.channel
        viewModelScope.launch {
            _uiState.update { it.copy(busy = true, message = "正在下发开闸指令…") }
            val result = container.controller(channel).openGate(reason.ifBlank { "未填写原因" })
            val message = when (result) {
                is GateResult.Success -> "开闸成功：${result.detail}"
                is GateResult.Failure -> "开闸失败（${result.code}）：${result.message}"
                is GateResult.NotConfigured -> result.message
            }
            container.logStore.add(
                GateEvent(
                    channel = channel,
                    action = "开闸请求",
                    message = "原因：${reason.ifBlank { "未填写原因" }}；结果：$message"
                )
            )
            _uiState.update { it.copy(busy = false, message = message, logs = container.logStore.all()) }
        }
        return true
    }

    fun refreshStatus() {
        viewModelScope.launch {
            val status = container.controller(_uiState.value.config.channel).queryStatus()
            _uiState.update { it.copy(status = status) }
        }
    }

    fun clearLogs() {
        container.logStore.clear()
        _uiState.update { it.copy(logs = emptyList()) }
    }

    fun demoPinHint(): String = container.preferences.demoPin
}
