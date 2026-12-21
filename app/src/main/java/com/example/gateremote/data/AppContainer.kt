package com.example.gateremote.data

import android.content.Context
import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfigProvider
import com.example.gateremote.core.GateController
import com.example.gateremote.transport.BleGateController
import com.example.gateremote.transport.DemoGateController
import com.example.gateremote.transport.HttpGateController
import com.example.gateremote.transport.MqttGateController

/** 手动依赖注入：实例都在 Application 级别，避免 Activity 重建时重复创建。 */
class AppContainer(context: Context) {
    val preferences = AppPreferences(context)
    val logStore = GateLogStore(context)

    private val configProvider: GateConfigProvider = preferences
    private val demo = DemoGateController()
    private val http = HttpGateController(configProvider)
    private val ble = BleGateController(configProvider)
    private val mqtt = MqttGateController(configProvider)

    /** 按当前配置返回对应 Controller。UI 与 ViewModel 不知道具体实现。 */
    fun controller(channel: Channel): GateController = when (channel) {
        Channel.DEMO -> demo
        Channel.HTTP -> http
        Channel.BLE -> ble
        Channel.MQTT -> mqtt
    }
}
