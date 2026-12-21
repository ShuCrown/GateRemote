package com.example.gateremote.core

import kotlinx.coroutines.flow.Flow

/**
 * 开闸能力契约。任何通道（HTTP / BLE / MQTT / 演示）都实现它。
 * 换通道 = 换实现类，不改 ViewModel 和 UI。
 */
interface GateController {
    val channel: Channel

    /** 执行一次开闸。reason 用于审计，例如 "业主授权-访客进入"。 */
    suspend fun openGate(reason: String): GateResult

    /** 查询道闸当前状态。 */
    suspend fun queryStatus(): GateStatus

    /** 通道事件流，ViewModel 收集后写入操作日志。 */
    fun observeEvents(): Flow<GateEvent>
}
