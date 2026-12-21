package com.example.gateremote.data

import android.content.Context
import android.content.SharedPreferences
import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateConfig
import com.example.gateremote.core.GateConfigProvider

/** 配置与鉴权的本地存储。骨架阶段用 SharedPreferences，不涉及网络传输。 */
class AppPreferences(context: Context) : GateConfigProvider {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("gate_remote", Context.MODE_PRIVATE)

    override fun current(): GateConfig = GateConfig(
        channel = runCatching { Channel.valueOf(prefs.getString(KEY_CHANNEL, Channel.DEMO.name)!!) }
            .getOrDefault(Channel.DEMO),
        httpBaseUrl = prefs.getString(KEY_HTTP_BASE, "") ?: "",
        httpOpenPath = prefs.getString(KEY_HTTP_OPEN, "/api/gate/open") ?: "/api/gate/open",
        httpStatusPath = prefs.getString(KEY_HTTP_STATUS, "/api/gate/status") ?: "/api/gate/status",
        httpToken = prefs.getString(KEY_HTTP_TOKEN, "") ?: "",
        bleDeviceAddress = prefs.getString(KEY_BLE_ADDR, "") ?: "",
        mqttBroker = prefs.getString(KEY_MQTT_BROKER, "") ?: "",
        mqttTopic = prefs.getString(KEY_MQTT_TOPIC, "") ?: "",
        mqttClientId = prefs.getString(KEY_MQTT_CLIENT, "") ?: ""
    )

    fun save(config: GateConfig) {
        prefs.edit()
            .putString(KEY_CHANNEL, config.channel.name)
            .putString(KEY_HTTP_BASE, config.httpBaseUrl)
            .putString(KEY_HTTP_OPEN, config.httpOpenPath)
            .putString(KEY_HTTP_STATUS, config.httpStatusPath)
            .putString(KEY_HTTP_TOKEN, config.httpToken)
            .putString(KEY_BLE_ADDR, config.bleDeviceAddress)
            .putString(KEY_MQTT_BROKER, config.mqttBroker)
            .putString(KEY_MQTT_TOPIC, config.mqttTopic)
            .putString(KEY_MQTT_CLIENT, config.mqttClientId)
            .apply()
    }

    /** 骨架阶段用固定 PIN 做演示，生产环境应替换为系统生物识别或服务端鉴权。 */
    fun verifyPin(input: String): Boolean = input == DEMO_PIN

    val demoPin: String = DEMO_PIN

    companion object {
        private const val KEY_CHANNEL = "channel"
        private const val KEY_HTTP_BASE = "http_base"
        private const val KEY_HTTP_OPEN = "http_open"
        private const val KEY_HTTP_STATUS = "http_status"
        private const val KEY_HTTP_TOKEN = "http_token"
        private const val KEY_BLE_ADDR = "ble_addr"
        private const val KEY_MQTT_BROKER = "mqtt_broker"
        private const val KEY_MQTT_TOPIC = "mqtt_topic"
        private const val KEY_MQTT_CLIENT = "mqtt_client"
        const val DEMO_PIN = "1234"
    }
}
