package com.example.gateremote.core

/** 控制通道。新增通道时只加枚举项 + 一个 GateController 实现，UI 不改动。 */
enum class Channel(val label: String) {
    DEMO("演示模式"),
    HTTP("厂商云 / HTTP"),
    BLE("蓝牙继电器"),
    MQTT("MQTT Broker")
}

/** 通道配置。字段先预留，拿到设备参数后直接填。 */
data class GateConfig(
    val channel: Channel = Channel.DEMO,
    val httpBaseUrl: String = "",
    val httpOpenPath: String = "/api/gate/open",
    val httpStatusPath: String = "/api/gate/status",
    val httpToken: String = "",
    val bleDeviceAddress: String = "",
    val mqttBroker: String = "",
    val mqttTopic: String = "",
    val mqttClientId: String = ""
)

/** 统一的开闸结果，UI 只依赖这个类型。 */
sealed class GateResult {
    data class Success(val detail: String = "") : GateResult()
    data class Failure(val code: Int, val message: String) : GateResult()
    data class NotConfigured(val message: String) : GateResult()
}

sealed class GateStatus {
    object Unknown : GateStatus()
    object Closed : GateStatus()
    object Opening : GateStatus()
    object Open : GateStatus()
    data class Error(val message: String) : GateStatus()
}

enum class EventLevel { INFO, WARN, ERROR }

/** 操作日志：谁、什么通道、做了什么、结果如何。 */
data class GateEvent(
    val id: Long = System.currentTimeMillis(),
    val timestamp: Long = System.currentTimeMillis(),
    val level: EventLevel = EventLevel.INFO,
    val channel: Channel = Channel.DEMO,
    val action: String = "",
    val message: String = ""
)

/** 配置读取接口，避免 Controller 直接依赖 Android Context。 */
fun interface GateConfigProvider {
    fun current(): GateConfig
}
