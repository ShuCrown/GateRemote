package com.example.gateremote.transport

import com.example.gateremote.core.Channel
import com.example.gateremote.core.EventLevel
import com.example.gateremote.core.GateConfigProvider
import com.example.gateremote.core.GateController
import com.example.gateremote.core.GateEvent
import com.example.gateremote.core.GateResult
import com.example.gateremote.core.GateStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * 通道 1：厂商云 / HTTP。
 *
 * 这是可运行的通用实现，但需要按实际厂商接口改三处：
 *   1) openGate 的请求路径与 JSON 字段名
 *   2) queryStatus 的响应结构
 *   3) 鉴权头（当前用 Bearer Token）
 *
 * 拿到接口文档后通常只改本文件，不动 UI / ViewModel。
 */
class HttpGateController(private val configProvider: GateConfigProvider) : GateController {
    override val channel: Channel = Channel.HTTP

    private val events = MutableSharedFlow<GateEvent>(extraBufferCapacity = 64)

    override suspend fun openGate(reason: String): GateResult = withContext(Dispatchers.IO) {
        val config = configProvider.current()
        if (config.httpBaseUrl.isBlank()) {
            return@withContext GateResult.NotConfigured("请先填写厂商接口地址")
        }

        val url = config.httpBaseUrl.trimEnd('/') + config.httpOpenPath
        val body = JSONObject().apply {
            put("reason", reason)
            put("channel", "android")
        }.toString()

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (config.httpToken.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${config.httpToken}")
                }
                doOutput = true
            }
            BufferedWriter(OutputStreamWriter(connection.outputStream, "UTF-8")).use { it.write(body) }

            val code = connection.responseCode
            val response = connection.inputStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                events.tryEmit(GateEvent(channel = channel, action = "开闸", message = "HTTP 开闸成功：$response"))
                GateResult.Success(response.ifBlank { "开闸指令已下发" })
            } else {
                val message = "HTTP $code：$response"
                events.tryEmit(GateEvent(level = EventLevel.ERROR, channel = channel, action = "开闸", message = message))
                GateResult.Failure(code, message)
            }
        } catch (t: Throwable) {
            val message = t.message ?: "未知网络错误"
            events.tryEmit(GateEvent(level = EventLevel.ERROR, channel = channel, action = "开闸", message = message))
            GateResult.Failure(-1, message)
        } finally {
            connection?.disconnect()
        }
    }

    override suspend fun queryStatus(): GateStatus = withContext(Dispatchers.IO) {
        val config = configProvider.current()
        if (config.httpBaseUrl.isBlank()) return@withContext GateStatus.Error("未配置接口地址")

        val url = config.httpBaseUrl.trimEnd('/') + config.httpStatusPath
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                if (config.httpToken.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer ${config.httpToken}")
                }
            }
            val code = connection.responseCode
            val response = connection.inputStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) return@withContext GateStatus.Error("HTTP $code")

            val state = runCatching { JSONObject(response).optString("state", "unknown") }.getOrDefault("unknown")
            when (state.lowercase()) {
                "open", "opened", "1" -> GateStatus.Open
                "closed", "close", "0" -> GateStatus.Closed
                else -> GateStatus.Error("未知状态：$state")
            }
        } catch (t: Throwable) {
            GateStatus.Error(t.message ?: "查询失败")
        } finally {
            connection?.disconnect()
        }
    }

    override fun observeEvents(): Flow<GateEvent> = events
}
