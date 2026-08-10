package com.xinyi.device.bluetooth;

import android.bluetooth.BluetoothAdapter;

/**
 * 蓝牙适配器开关状态
 *
 * @author 新一
 * @date 2026/8/10 10:02
 */
public enum BluetoothAdapterState {

    /**
     * 已关闭
     */
    OFF,

    /**
     * 正在打开
     */
    TURNING_ON,

    /**
     * 已打开
     */
    ON,

    /**
     * 正在关闭
     */
    TURNING_OFF,

    /**
     * 未知或不可用
     */
    UNKNOWN;

    /**
     * 将 {@link BluetoothAdapter} 状态常量映射为枚举
     *
     * @param state 适配器状态常量
     */
    public static BluetoothAdapterState fromAdapter(int state) {
        switch (state) {
            case BluetoothAdapter.STATE_OFF:
                return OFF;
            case BluetoothAdapter.STATE_TURNING_ON:
                return TURNING_ON;
            case BluetoothAdapter.STATE_ON:
                return ON;
            case BluetoothAdapter.STATE_TURNING_OFF:
                return TURNING_OFF;
            default:
                return UNKNOWN;
        }
    }
}