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
 * 通道 4：MQTT。适用于控制器已接入 MQTT Broker 的场景。
 *
 * 骨架阶段只定义契约：返回 NotConfigured。
 * 拿到 Broker 地址、Topic 与报文格式后在本文件接入：
 *   1) 连接 mqttBroker，clientId 用 config.mqttClientId
 *   2) openGate 向 mqttTopic 发布开闸报文
 *   3) 订阅状态 Topic，映射到 observeEvents()
 *
 * 是否启用 MQTT 取决于厂商控制器是否暴露 Broker，不要默认假设支持。
 */
class MqttGateController(private val configProvider: GateConfigProvider) : GateController {
    override val channel: Channel = Channel.MQTT

    private val events = MutableSharedFlow<GateEvent>(extraBufferCapacity = 64)
    private val notReady = "MQTT 通道待接入：需要 Broker 地址、Topic 与报文格式"

    override suspend fun openGate(reason: String): GateResult {
        events.tryEmit(GateEvent(channel = channel, action = "开闸", message = notReady))
        return GateResult.NotConfigured(notReady)
    }

    override suspend fun queryStatus(): GateStatus = GateStatus.Error(notReady)

    override fun observeEvents(): Flow<GateEvent> = events
}
