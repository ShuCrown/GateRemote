package com.example.gateremote.transport

import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfigProvider
import com.example.gateremote.core.GateController
import com.example.gateremote.core.GateEvent
import com.example.gateremote.core.GateResult
import com.example.gateremote.core.GateStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * 通道 3：手机 --蓝牙--> ESP32/继电器 --并接--> 道闸手动开闸端子。
 *
 * 骨架阶段只定义契约：不扫描、不连接、不发指令，明确返回 NotConfigured。
 * 拿到硬件后在本文件接入 Android BLE GATT：
 *   1) 扫描并连接 config.bleDeviceAddress
 *   2) 找到写特征（Characteristic），发送开闸指令字节
 *   3) 订阅通知特征，把设备状态映射到 observeEvents()
 *
 * 注意：Android 12+ 需要 BLUETOOTH_CONNECT 运行时权限，届时在 UI 层申请。
 */
class BleGateController(private val configProvider: GateConfigProvider) : GateController {
    override val channel: Channel = Channel.BLE

    private val events = MutableSharedFlow<GateEvent>(extraBufferCapacity = 64)
    private val notReady = "蓝牙通道待接入：需要 ESP32 继电器硬件与设备地址"

    override suspend fun openGate(reason: String): GateResult {
        events.tryEmit(GateEvent(channel = channel, action = "开闸", message = notReady))
        return GateResult.NotConfigured(notReady)
    }

    override suspend fun queryStatus(): GateStatus = GateStatus.Error(notReady)

    override fun observeEvents(): Flow<GateEvent> = events
}
