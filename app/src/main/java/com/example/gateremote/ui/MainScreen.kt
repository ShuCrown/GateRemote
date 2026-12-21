package com.example.gateremote.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfig
import com.example.gateremote.core.GateStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var tab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("道闸遥控 · 骨架 v0.1") },
                actions = {
                    IconButton(onClick = { viewModel.refreshStatus() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新状态")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { tab = 0 }, modifier = Modifier.weight(1f), enabled = tab != 0) { Text("控制") }
                OutlinedButton(onClick = { tab = 1 }, modifier = Modifier.weight(1f), enabled = tab != 1) { Text("配置") }
                OutlinedButton(onClick = { tab = 2 }, modifier = Modifier.weight(1f), enabled = tab != 2) { Text("日志") }
            }

            when (tab) {
                0 -> ControlTab(viewModel, state)
                1 -> ConfigTab(viewModel, state.config)
                2 -> LogTab(viewModel, state)
            }
        }
    }
}

@Composable
private fun ControlTab(viewModel: MainViewModel, state: MainUiState) {
    var reason by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("当前通道：${state.config.channel.label}", style = MaterialTheme.typography.titleMedium)
            Text("道闸状态：${statusText(state.status)}", style = MaterialTheme.typography.bodyMedium)
            Text("演示 PIN：${viewModel.demoPinHint()}", style = MaterialTheme.typography.bodySmall)
        }
    }

    OutlinedTextField(
        value = reason,
        onValueChange = { reason = it },
        label = { Text("开闸原因（会写入日志）") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    Button(
        onClick = { showPinDialog = true },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        enabled = !state.busy
    ) {
        Text(if (state.busy) "指令下发中…" else "开闸")
    }

    if (state.message.isNotBlank()) {
        Text(state.message, style = MaterialTheme.typography.bodyMedium)
    }

    Text(
        "提示：当前为骨架，演示通道会模拟开闸/落杆；其余通道需先在有授权的设备上完成接入。",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (showPinDialog) {
        PinDialog(
            onDismiss = { showPinDialog = false },
            onConfirm = { pin ->
                val accepted = viewModel.openGate(reason, pin)
                showPinDialog = false
                if (accepted) reason = ""
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("输入 PIN 确认开闸") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text("PIN") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(pin) }) { Text("确认") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun ConfigTab(viewModel: MainViewModel, config: GateConfig) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("控制通道", style = MaterialTheme.typography.titleMedium)
        Channel.values().forEach { channel ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = config.channel == channel, onClick = { viewModel.selectChannel(channel) })
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = config.channel == channel, onClick = { viewModel.selectChannel(channel) })
                Text(channel.label)
            }
        }

        Divider()
        Text("通道参数（拿到设备/接口信息后填写）", style = MaterialTheme.typography.titleMedium)

        when (config.channel) {
            Channel.HTTP -> {
                OutlinedTextField(
                    value = config.httpBaseUrl,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(httpBaseUrl = v) } },
                    label = { Text("接口 Base URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = config.httpOpenPath,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(httpOpenPath = v) } },
                    label = { Text("开闸路径") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = config.httpToken,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(httpToken = v) } },
                    label = { Text("Bearer Token") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Channel.BLE -> {
                OutlinedTextField(
                    value = config.bleDeviceAddress,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(bleDeviceAddress = v) } },
                    label = { Text("BLE 设备 MAC 地址") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Channel.MQTT -> {
                OutlinedTextField(
                    value = config.mqttBroker,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(mqttBroker = v) } },
                    label = { Text("Broker 地址") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = config.mqttTopic,
                    onValueChange = { v -> viewModel.updateConfig { it.copy(mqttTopic = v) } },
                    label = { Text("开闸 Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Channel.DEMO -> {
                Text("演示模式不需要参数，可直接体验开闸与日志流程。", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun LogTab(viewModel: MainViewModel, state: MainUiState) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("操作日志（最近 ${state.logs.size} 条）", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { viewModel.clearLogs() }) { Text("清空") }
        }
        if (state.logs.isEmpty()) {
            Text("暂无日志", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.logs) { event ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${formatTime(event.timestamp)} · ${event.channel.label} · ${event.action}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(event.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

private fun statusText(status: GateStatus): String = when (status) {
    GateStatus.Unknown -> "未知（点击右上角刷新）"
    GateStatus.Closed -> "已落杆"
    GateStatus.Opening -> "开闸中"
    GateStatus.Open -> "已抬杆"
    is GateStatus.Error -> "异常：${status.message}"
}

private fun formatTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
