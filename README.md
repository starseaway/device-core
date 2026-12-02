# Device Core 安卓设备状态核心库

A modern Android device capability library — organized by domain, powered by snapshots and monitors.

<div align="center">

  <img src="device-toolkit-logo.svg" width="420" alt="Device Core Logo">

</div>

![Version](https://img.shields.io/badge/version-3.3.0-blue)
![License](https://img.shields.io/badge/license-Apache%202.0-green)
![API](https://img.shields.io/badge/API-19%2B-brightgreen)

## 一、简介

Device Core 是一个面向 Android 设备运行环境的能力访问库。

本库主要封装系统 API，并按领域组织设备状态，以提供统一的状态快照查询接口，以及针对关键状态变化的轻量监听能力。

支持：

- 存储 / 内存 / CPU 状态
- 电池与热状态
- 网络连接与网络详情
- 显示与音频环境
- 蓝牙适配器状态
- 权限状态
- 应用信息与进程状态
- 系统时间变化等轻量事件监听

---

## 二、SDK 适用范围

| 项目         | 要求                 |
|------------|--------------------|
| Min SDK    | 19（Android 4.4）及以上 |
| JVM Target | 1.8                |

---

## 三、集成方式

### 1. 添加仓库

```groovy
maven {
    url 'https://jitpack.io'
}
```

### 2. 添加依赖

```groovy
implementation 'com.github.starseaway:device-core:3.3.0'
```

```kotlin
implementation("com.github.starseaway:device-core:3.3.0")
```

### 3. 初始化

默认自动完成初始化；如需显式调用：

```kotlin
DeviceContext.init(this)
```

---

## 四、快速开始

### 1. 应用操作 / 元数据 / 进程

```kotlin
val versionName = AppManager.getAppVersionName()
AppManager.openApp("com.example.app")

val meta = AppMetaInfo.getAppMetaSnapshot()
val installer = meta.installerPackageName
val signs = meta.signingSha256

val mainProcess = AppProcessInfo.isMainProcess()
val running = AppProcessInfo.isAppProcessRunning()
```

### 2. 设备信息

```kotlin
val model = DeviceInfo.getDeviceModel()
val brand = DeviceInfo.getDeviceBrand()
val sdkInt = DeviceInfo.getSDK_INT()
```

### 3. 存储 / 内存 / 电池 / 热状态

```kotlin
val storage = StorageInfo.getDeviceStorageSpaces()
val memory = MemoryInfo.getMemorySpaces()

val battery = BatteryInfo.getBatterySnapshot()
battery.health
battery.temperatureCelsius

val thermal = ThermalInfo.getThermalSnapshot()
```

### 4. 网络详情与监听

```kotlin
val network = NetworkInfo.getNetworkSnapshot()
network.type
network.isMetered

val monitor = NetworkStatusMonitor(object : NetworkStatusListener {
    override fun onNetworkConnected(network: Network) { }
    override fun onNetworkDisconnected(network: Network) { }
})
monitor.register()
```

### 5. 显示 / 音频

```kotlin
val display = DisplayInfo.getDisplaySnapshot()
display.refreshRateHz
display.brightness

val audio = AudioInfo.getAudioSnapshot()
audio.mediaVolume
audio.isWiredHeadsetOn

AudioController.setMediaVolume(8, showUi = true)
AudioController.raiseMediaVolume(showUi = false)
```

### 6. 蓝牙

需要查询 SPP 等经典蓝牙链路时，在建立连接前主动开启追踪；可在应用启动或蓝牙功能启用时调用。
功能结束时停止追踪，注销广播并清除记录。连接查询会合并追踪记录与系统 Profile 状态。

```kotlin
BluetoothInfo.startTracking()
// 使用蓝牙功能
BluetoothInfo.stopTracking()
```

```kotlin
// 轻量查询
BluetoothInfo.isEnabled()
BluetoothInfo.isConnected()

// 连接 / 配对设备
val connected = BluetoothInfo.getConnectedDevices()
val bonded = BluetoothInfo.getBondedDevices()

// 需要完整信息时再取快照
val bt = BluetoothInfo.getBluetoothSnapshot()

BluetoothController.enableOrOpenSettings()

BluetoothStateMonitor { state ->
    // 蓝牙适配器开关变化
}.also { it.register() }

BluetoothConnectionMonitor { connected, devices ->
    // 连接集合变化
}.also { it.register() }
```

### 7. 权限状态（只查询，不申请）

```kotlin
val cameraOk = PermissionInfo.isGranted(Manifest.permission.CAMERA)
val notifyOk = PermissionInfo.areNotificationsEnabled()
```

### 8. 电池监听 / 分钟跳动

```kotlin
BatteryLevelMonitor { level, scale, isCharging -> }.also {
    it.register()
}

TimeTickMonitor {
    // 系统分钟跳动
}.also { it.register() }
```

### 9. 屏幕适配 / Shell

```kotlin
val px = DensityUtil.dip2px(16f)
val result = ShellUtil.execCommand(listOf("ls"), ShellUtil.isCheckRoot())
```

## 五、版本记录

### 3.3.0（待发布）

- 补齐 SPP 等经典蓝牙设备的连接状态查询与回调。
- 新增蓝牙链路追踪的显式启停接口，支持按需注册和释放监听。
