package com.example.gateremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfig
import com.example.gateremote.core.GateStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var tab by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = BgGray,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgGray)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    "道闸遥控",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                IconButton(
                    onClick = { viewModel.refreshStatus() },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新状态",
                        tint = DarkText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BgGray)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavTab("控制", tab == 0, Modifier.weight(1f)) { tab = 0 }
                NavTab("配置", tab == 1, Modifier.weight(1f)) { tab = 1 }
                NavTab("日志", tab == 2, Modifier.weight(1f)) { tab = 2 }
            }
            when (tab) {
                0 -> ControlTab(viewModel, state)
                1 -> ConfigTab(viewModel, state.config)
                2 -> LogTab(viewModel, state)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NavTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Teal else Color(0xFFF2F2F2))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else GrayText
        )
    }
}

@Composable
private fun WhiteCard(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(radius),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(content = content)
    }
}

@Composable
private fun tealTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = DarkText,
    unfocusedTextColor = DarkText,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color(0xFFF7F7F7),
    focusedBorderColor = Teal,
    unfocusedBorderColor = Teal.copy(alpha = 0.3f),
    focusedLabelColor = Teal,
    unfocusedLabelColor = GrayText,
    cursorColor = Teal
)

@Composable
private fun ControlTab(viewModel: MainViewModel, state: MainUiState) {
    var reason by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }

    val isOpen = state.status is GateStatus.Open || state.status is GateStatus.Opening

    WhiteCard(radius = 20.dp) {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Teal.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "闸",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Teal
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "道闸状态",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(statusText(state.status), fontSize = 14.sp, color = GrayText)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isOpen) Teal else LightGrayText),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (isOpen) "开" else "关",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(DividerGray))
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                InfoColumn("当前通道", state.config.channel.label)
                Box(Modifier.width(1.dp).height(36.dp).background(DividerGray))
                InfoColumn("演示 PIN", viewModel.demoPinHint())
            }
        }
    }

    OutlinedTextField(
        value = reason,
        onValueChange = { reason = it },
        label = { Text("开闸原因（会写入日志）") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = tealTextFieldColors()
    )

    Button(
        onClick = { showPinDialog = true },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        enabled = !state.busy,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Teal,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFD9D9D9),
            disabledContentColor = Color.White
        )
    ) {
        Text(
            if (state.busy) "指令下发中…" else "开闸",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    if (state.message.isNotBlank()) {
        Text(state.message, fontSize = 14.sp, color = Teal)
    }

    Text(
        "提示：当前为骨架，演示通道会模拟开闸/落杆；其余通道需先在有授权的设备上完成接入。",
        fontSize = 12.sp,
        color = GrayText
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

@Composable
private fun InfoColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = GrayText)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            maxLines = 1
        )
    }
}

@Composable
private fun PinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "输入 PIN 确认开闸",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text("PIN") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = tealTextFieldColors(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(pin) },
                colors = ButtonDefaults.textButtonColors(contentColor = Teal)
            ) {
                Text("确认", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = GrayText) }
        }
    )
}

@Composable
private fun ConfigTab(viewModel: MainViewModel, config: GateConfig) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WhiteCard {
            Column(Modifier.padding(16.dp)) {
                Text("控制通道", fontSize = 14.sp, color = GrayText)
                Spacer(Modifier.height(8.dp))
                Channel.values().forEach { channel ->
                    val selected = config.channel == channel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = selected, onClick = { viewModel.selectChannel(channel) })
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { viewModel.selectChannel(channel) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Teal,
                                unselectedColor = LightGrayText
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            channel.label,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Teal else DarkText
                        )
                    }
                }
            }
        }

        WhiteCard {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("通道参数（拿到设备/接口信息后填写）", fontSize = 14.sp, color = GrayText)
                when (config.channel) {
                    Channel.HTTP -> {
                        ConfigField("接口 Base URL", config.httpBaseUrl) { v ->
                            viewModel.updateConfig { it.copy(httpBaseUrl = v) }
                        }
                        ConfigField("开闸路径", config.httpOpenPath) { v ->
                            viewModel.updateConfig { it.copy(httpOpenPath = v) }
                        }
                        ConfigField("Bearer Token", config.httpToken) { v ->
                            viewModel.updateConfig { it.copy(httpToken = v) }
                        }
                    }
                    Channel.BLE -> {
                        ConfigField("BLE 设备 MAC 地址", config.bleDeviceAddress) { v ->
                            viewModel.updateConfig { it.copy(bleDeviceAddress = v) }
                        }
                    }
                    Channel.MQTT -> {
                        ConfigField("Broker 地址", config.mqttBroker) { v ->
                            viewModel.updateConfig { it.copy(mqttBroker = v) }
                        }
                        ConfigField("开闸 Topic", config.mqttTopic) { v ->
                            viewModel.updateConfig { it.copy(mqttTopic = v) }
                        }
                    }
                    Channel.DEMO -> {
                        Text(
                            "演示模式不需要参数，可直接体验开闸与日志流程。",
                            fontSize = 14.sp,
                            color = GrayText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = tealTextFieldColors()
    )
}

@Composable
private fun LogTab(viewModel: MainViewModel, state: MainUiState) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "操作日志（最近 ${state.logs.size} 条）",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            TextButton(
                onClick = { viewModel.clearLogs() },
                colors = ButtonDefaults.textButtonColors(contentColor = Teal)
            ) {
                Text("清空", fontSize = 14.sp)
            }
        }
        if (state.logs.isEmpty()) {
            WhiteCard {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无日志", fontSize = 14.sp, color = GrayText)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.logs) { event ->
                    WhiteCard(radius = 12.dp) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Text(
                                "${formatTime(event.timestamp)} · ${event.channel.label} · ${event.action}",
                                fontSize = 11.sp,
                                color = LightGrayText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(event.message, fontSize = 14.sp, color = DarkText)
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
