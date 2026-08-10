package com.xinyi.device.bluetooth;

import androidx.annotation.NonNull;

/**
 * 已配对蓝牙设备快照
 *
 * @author 新一
 * @date 2026/8/10 10:29
 */
public final class BluetoothDeviceSnapshot {

    /**
     * 设备名称；不可用为空字符串
     */
    @NonNull
    private final String name;

    /**
     * 设备地址（MAC）；不可用为空字符串
     */
    @NonNull
    private final String address;

    /**
     * 绑定状态（{@link android.bluetooth.BluetoothDevice} BOND_*）
     */
    private final int bondState;

    /**
     * 设备类型（{@link android.bluetooth.BluetoothDevice} DEVICE_TYPE_*）；不可用为 -1
     */
    private final int deviceType;

    /**
     * @param name 设备名称
     * @param address 设备地址
     * @param bondState 绑定状态
     * @param deviceType 设备类型
     */
    public BluetoothDeviceSnapshot(
            @NonNull String name,
            @NonNull String address,
            int bondState,
            int deviceType
    ) {
        this.name = name;
        this.address = address;
        this.bondState = bondState;
        this.deviceType = deviceType;
    }

    /**
     * @return 设备名称
     */
    @NonNull
    public String getName() {
        return name;
    }

    /**
     * @return 设备地址
     */
    @NonNull
    public String getAddress() {
        return address;
    }

    /**
     * @return 绑定状态
     */
    public int getBondState() {
        return bondState;
    }

    /**
     * @return 设备类型；不可用为 -1
     */
    public int getDeviceType() {
        return deviceType;
    }
}