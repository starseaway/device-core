package com.xinyi.device.bluetooth;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.xinyi.device.DeviceContext;
import com.xinyi.device.permission.PermissionInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 蓝牙信息查询
 *
 * <p> 提供适配器状态与已配对设备的一次性读取 </p>
 *
 * @author 新一
 * @date 2026/8/10 11:00
 */
public final class BluetoothInfo {

    private BluetoothInfo() { }

    /**
     * 读取当前蓝牙快照
     */
    @NonNull
    public static BluetoothSnapshot getBluetoothSnapshot() {
        boolean supported = isBluetoothSupported();
        boolean bleSupported = isBleSupported();
        boolean connectGranted = hasConnectPermission();

        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (!supported || adapter == null) {
            return new BluetoothSnapshot(
                    false,
                    bleSupported,
                    false,
                    BluetoothAdapterState.UNKNOWN,
                    "",
                    connectGranted,
                    Collections.<BluetoothDeviceSnapshot>emptyList()
            );
        }

        BluetoothAdapterState state = readState(adapter);
        boolean enabled = state == BluetoothAdapterState.ON;
        String name = readName(adapter, connectGranted);
        List<BluetoothDeviceSnapshot> bonded = readBondedDevices(adapter, connectGranted);

        return new BluetoothSnapshot(
                true,
                bleSupported,
                enabled,
                state,
                name,
                connectGranted,
                bonded
        );
    }

    /**
     * 设备是否支持经典蓝牙
     *
     * @return true 表示支持
     */
    public static boolean isBluetoothSupported() {
        return DeviceContext.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
                && DeviceContext.getBluetoothAdapter() != null;
    }

    /**
     * 设备是否支持 BLE
     *
     * @return true 表示支持
     */
    public static boolean isBleSupported() {
        return DeviceContext.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE);
    }

    /**
     * 蓝牙适配器是否已开启
     *
     * @return true 表示已开启；不支持或无权限时返回 false
     */
    public static boolean isEnabled() {
        return getBluetoothSnapshot().isEnabled();
    }

    /**
     * 当前适配器开关状态
     *
     * @return 开关状态
     */
    @NonNull
    public static BluetoothAdapterState getAdapterState() {
        return getBluetoothSnapshot().getState();
    }

    /**
     * 是否具备蓝牙连接权限
     *
     * <p> API 31 以下视为已具备（由 Manifest 声明的旧权限覆盖）。 </p>
     *
     * @return true 表示可调用需要连接权限的接口
     */
    public static boolean hasConnectPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        return PermissionInfo.isGranted(Manifest.permission.BLUETOOTH_CONNECT);
    }

    /**
     * 是否具备蓝牙扫描权限
     *
     * <p> API 31 以下视为已具备。 </p>
     *
     * @return true 表示可调用需要扫描权限的接口
     */
    public static boolean hasScanPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        return PermissionInfo.isGranted(Manifest.permission.BLUETOOTH_SCAN);
    }

    /**
     * 读取适配器状态
     *
     * @param adapter 适配器
     * @return 开关状态
     */
    @NonNull
    public static BluetoothAdapterState readState(@NonNull BluetoothAdapter adapter) {
        try {
            return BluetoothAdapterState.fromAdapter(adapter.getState());
        } catch (SecurityException ignored) {
            return BluetoothAdapterState.UNKNOWN;
        }
    }

    /**
     * 读取本机蓝牙名称
     *
     * @param adapter 适配器
     * @param connectGranted 是否具备连接权限
     * @return 名称；不可用时为空字符串
     */
    @NonNull
    public static String readName(@NonNull BluetoothAdapter adapter, boolean connectGranted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !connectGranted) {
            return "";
        }
        try {
            String name = adapter.getName();
            return name != null ? name : "";
        } catch (SecurityException ignored) {
            return "";
        }
    }

    /**
     * 读取已配对设备列表
     *
     * @param adapter 适配器
     * @param connectGranted 是否具备连接权限
     * @return 已配对设备；无权限时返回空列表
     */
    @NonNull
    public static List<BluetoothDeviceSnapshot> readBondedDevices(@NonNull BluetoothAdapter adapter, boolean connectGranted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !connectGranted) {
            return Collections.emptyList();
        }
        try {
            Set<BluetoothDevice> bonded = adapter.getBondedDevices();
            if (bonded == null || bonded.isEmpty()) {
                return Collections.emptyList();
            }
            List<BluetoothDeviceSnapshot> result = new ArrayList<>(bonded.size());
            for (BluetoothDevice device : bonded) {
                result.add(toDeviceSnapshot(device));
            }
            return result;
        } catch (SecurityException ignored) {
            return Collections.emptyList();
        }
    }

    /**
     * 将系统设备对象转换为快照
     *
     * @param device 系统蓝牙设备
     */
    @NonNull
    public static BluetoothDeviceSnapshot toDeviceSnapshot(@Nullable BluetoothDevice device) {
        if (device == null) {
            return new BluetoothDeviceSnapshot("", "", BluetoothDevice.BOND_NONE, -1);
        }
        String name = "";
        String address = "";
        int bondState = BluetoothDevice.BOND_NONE;
        int deviceType = -1;
        try {
            String rawName = device.getName();
            if (rawName != null) {
                name = rawName;
            }
        } catch (SecurityException ignored) {
            // ignore
        }
        try {
            String rawAddress = device.getAddress();
            if (rawAddress != null) {
                address = rawAddress;
            }
        } catch (SecurityException ignored) {
            // ignore
        }
        try {
            bondState = device.getBondState();
        } catch (SecurityException ignored) {
            // ignore
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            try {
                deviceType = device.getType();
            } catch (SecurityException ignored) {
                // ignore
            }
        }
        return new BluetoothDeviceSnapshot(name, address, bondState, deviceType);
    }
}