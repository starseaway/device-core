package com.xinyi.device.bluetooth;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * 蓝牙连接状态监听回调
 *
 * @author 新一
 * @date 2026/8/12 10:53
 */
public interface BluetoothConnectionListener {

    /**
     * 连接集合发生变化
     *
     * @param connected 当前是否仍有已连接设备
     * @param connectedDevices 当前已连接设备列表
     */
    void onBluetoothConnectionChanged(boolean connected, @NonNull List<BluetoothDeviceSnapshot> connectedDevices);
}