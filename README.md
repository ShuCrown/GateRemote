# GateRemote 道闸遥控 · 骨架 v0.1

一个通道无关的安卓骨架：UI、鉴权、日志已跑通，开闸能力抽象成 `GateController`，四种通道各一个实现。目前仅「演示模式」可用，其余通道留待拿到设备/接口参数后填空。

## 构建与运行

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

版本组合：Gradle 7.6.4 / AGP 7.4.2 / Kotlin 1.8.22 / Compose Compiler 1.4.8 / compileSdk 33。选这套是为了兼容本机 JDK 11，不需升级 JDK。

## 现在能做什么

- 演示模式：填开闸原因 → 点「开闸」→ 输入演示 PIN `1234` → 模拟抬杆、2.5 秒后落杆
- 配置页：切换通道、填写通道参数；日志页：查看/清空每一次开闸请求与通道事件
- 鉴权：PIN 错误时直接拒绝，不下发任何指令

## 目录结构

```
core/        GateController 接口 + 数据模型（UI 只依赖这一层）
transport/   四个通道实现：Demo / Http / Ble / Mqtt
data/        配置、鉴权、操作日志（SharedPreferences）
ui/          Compose 页面 + ViewModel
```

## 拿到通道参数后改哪里

| 通道 | 文件 | 要填的东西 |
|---|---|---|
| 厂商云 HTTP | `transport/HttpGateController.kt` | 请求路径、JSON 字段名、鉴权头；`queryStatus` 的响应结构 |
| 蓝牙继电器 | `transport/BleGateController.kt` | Android BLE GATT 扫描/连接/写特征；Android 12+ 需运行时权限 |
| MQTT | `transport/MqttGateController.kt` | Broker、Topic、报文格式、状态订阅 |
| 新增通道 | 新建实现 + `AppContainer.controller()` 加分支 | 枚举加一项即可，UI 自动出现该选项 |

## 重要提醒

- 演示 PIN 是硬编码明文，仅用于骨架；正式使用请换成系统生物识别或服务端鉴权。
- 道闸是公共设施。接入真实通道前需取得物业/维保方授权，App 内应保留操作日志、单次开闸，不要做常开或无人值守放行。
- 从照片看不出设备品牌。墙面电话 `18918050144` 大概率是安装/维保商，先问品牌型号和是否有官方接口/App，再决定接哪条通道。
