package com.xinyi.device.bluetooth;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/**
 * 蓝牙状态快照
 *
 * @author 新一
 * @date 2026/8/10 10:40
 */
public final class BluetoothSnapshot {

    /**
     * 是否支持经典蓝牙
     */
    private final boolean supported;

    /**
     * 是否支持 BLE
     */
    private final boolean bleSupported;

    /**
     * 适配器是否已开启
     */
    private final boolean enabled;

    /**
     * 是否存在已连接设备（常见 Profile）
     */
    private final boolean connected;

    /**
     * 蓝牙适配器状态
     */
    @NonNull
    private final BluetoothAdapterState state;

    /**
     * 本机蓝牙名称；不可用为空字符串
     */
    @NonNull
    private final String name;

    /**
     * 是否具备连接类蓝牙权限
     */
    private final boolean connectPermissionGranted;

    /**
     * 已配对设备
     */
    @NonNull
    private final List<BluetoothDeviceSnapshot> bondedDevices;

    /**
     * 当前已连接设备
     */
    @NonNull
    private final List<BluetoothDeviceSnapshot> connectedDevices;

    /**
     * 构造函数
     */
    public BluetoothSnapshot(
            boolean supported,
            boolean bleSupported,
            boolean enabled,
            boolean connected,
            @NonNull BluetoothAdapterState state,
            @NonNull String name,
            boolean connectPermissionGranted,
            @NonNull List<BluetoothDeviceSnapshot> bondedDevices,
            @NonNull List<BluetoothDeviceSnapshot> connectedDevices
    ) {
        this.supported = supported;
        this.bleSupported = bleSupported;
        this.enabled = enabled;
        this.connected = connected;
        this.state = state;
        this.name = name;
        this.connectPermissionGranted = connectPermissionGranted;
        this.bondedDevices = Collections.unmodifiableList(bondedDevices);
        this.connectedDevices = Collections.unmodifiableList(connectedDevices);
    }

    public boolean isSupported() {
        return supported;
    }

    public boolean isBleSupported() {
        return bleSupported;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * @return 是否存在已连接设备
     */
    public boolean isConnected() {
        return connected;
    }

    @NonNull
    public BluetoothAdapterState getState() {
        return state;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public boolean isConnectPermissionGranted() {
        return connectPermissionGranted;
    }

    @NonNull
    public List<BluetoothDeviceSnapshot> getBondedDevices() {
        return bondedDevices;
    }

    public int getBondedDeviceCount() {
        return bondedDevices.size();
    }

    /**
     * @return 当前已连接设备（只读）
     */
    @NonNull
    public List<BluetoothDeviceSnapshot> getConnectedDevices() {
        return connectedDevices;
    }

    /**
     * @return 已连接设备数量
     */
    public int getConnectedDeviceCount() {
        return connectedDevices.size();
    }
}