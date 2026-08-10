package com.xinyi.device.bluetooth;

import androidx.annotation.NonNull;

/**
 * 蓝牙适配器状态监听回调
 *
 * @author 新一
 * @date 2026/8/10 11:40
 */
public interface BluetoothStateListener {

    /**
     * 适配器开关状态变化
     *
     * @param state 最新状态
     */
    void onBluetoothStateChanged(@NonNull BluetoothAdapterState state);
}