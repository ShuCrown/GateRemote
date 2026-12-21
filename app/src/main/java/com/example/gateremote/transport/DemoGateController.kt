package com.example.gateremote.transport

import com.example.gateremote.core.Channel
import com.example.gateremote.core.GateController
import com.example.gateremote.core.GateEvent
import com.example.gateremote.core.GateResult
import com.example.gateremote.core.GateStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * 演示通道：不接触任何真实设备，用状态机模拟一次开闸全过程。
 * 作用是在没有设备侧权限时把 UI、鉴权、日志链路完整跑通。
 */
class DemoGateController : GateController {
    override val channel: Channel = Channel.DEMO

    private val events = MutableSharedFlow<GateEvent>(extraBufferCapacity = 64)
    private val status = MutableStateFlow<GateStatus>(GateStatus.Closed)
    private var opening = false

    override suspend fun openGate(reason: String): GateResult {
        if (opening) return GateResult.Failure(409, "道闸正在开闸中")
        opening = true
        status.value = GateStatus.Opening
        events.tryEmit(GateEvent(level = com.example.gateremote.core.EventLevel.INFO, channel = channel, action = "开闸", message = "演示开闸开始，原因：$reason"))
        delay(600)
        status.value = GateStatus.Open
        events.tryEmit(GateEvent(channel = channel, action = "开闸", message = "演示开闸成功"))
        delay(2500)
        status.value = GateStatus.Closed
        events.tryEmit(GateEvent(channel = channel, action = "落杆", message = "演示道闸已自动落杆"))
        opening = false
        return GateResult.Success("演示开闸成功，道闸 2.5 秒后自动落杆")
    }

    override suspend fun queryStatus(): GateStatus = status.value

    override fun observeEvents(): Flow<GateEvent> = events
}
