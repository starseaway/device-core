package com.xinyi.device.bluetooth;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.xinyi.device.DeviceContext;
import com.xinyi.device.permission.PermissionInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 蓝牙信息查询
 * 
 * @author 新一
 * @date 2026/8/10 11:00
 */
public final class BluetoothInfo {

    /**
     * 读取连接设备时等待 Profile Proxy 的超时时间
     */
    private static final long PROFILE_PROXY_TIMEOUT_MS = 250L;

    /**
     * 用于判断 “是否已连接” 的常见 Profile（同步、无 Proxy）
     */
    private static final int[] CONNECTION_STATE_PROFILES = buildConnectionStateProfiles();

    /**
     * 用于枚举已连接设备的 Profile（短生命周期 Proxy）
     */
    private static final int[] CONNECTED_DEVICE_PROFILES = buildConnectedDeviceProfiles();

    private BluetoothInfo() { }

    /**
     * 开启蓝牙链路追踪
     *
     * <p> 在建立连接前调用，记录 SPP 等经典蓝牙链路；重复开启只注册一次广播。</p>
     */
    public static void startTracking() {
        BluetoothLinks.init(DeviceContext.getApplication());
    }

    /**
     * 停止蓝牙链路追踪
     *
     * <p> 注销追踪广播并清除已记录的链路；可重复调用，之后允许重新开启。</p>
     */
    public static void stopTracking() {
        BluetoothLinks.stop(DeviceContext.getApplication());
    }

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
            return emptySnapshot(bleSupported, connectGranted);
        }

        BluetoothAdapterState state = readState(adapter);
        boolean enabled = state == BluetoothAdapterState.ON;
        if (!enabled) {
            return new BluetoothSnapshot(
                    true,
                    bleSupported,
                    false,
                    false,
                    state,
                    readName(adapter, connectGranted),
                    connectGranted,
                    Collections.<BluetoothDeviceSnapshot>emptyList(),
                    Collections.<BluetoothDeviceSnapshot>emptyList()
            );
        }

        List<BluetoothDeviceSnapshot> bonded = readBondedDevices(adapter, connectGranted);
        List<BluetoothDeviceSnapshot> connectedDevices = readConnectedDevices(adapter, connectGranted);
        boolean connected = !connectedDevices.isEmpty() || hasConnectedProfile(adapter);

        return new BluetoothSnapshot(
                true,
                bleSupported,
                true,
                connected,
                state,
                readName(adapter, connectGranted),
                connectGranted,
                bonded,
                connectedDevices
        );
    }

    /**
     * 蓝牙是否已开启
     */
    public static boolean isEnabled() {
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return false;
        }
        try {
            return adapter.isEnabled();
        } catch (SecurityException ignored) {
            return false;
        }
    }

    /**
     * 是否存在已连接的蓝牙设备
     *
     * <p> 合并应用运行期间的 ACL 链路与常见 Profile 连接状态。</p>
     */
    public static boolean isConnected() {
        if (!isEnabled() || !hasConnectPermission()) {
            return false;
        }
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return false;
        }
        if (BluetoothLinks.isConnected() || hasConnectedProfile(adapter)) {
            return true;
        }
        return !readGattConnectedDevices().isEmpty();
    }

    /**
     * 当前已连接设备列表
     *
     * <p> 合并 ACL 链路记录与 Profile 设备，按设备地址去重。
     * A2DP/Headset 等 Profile 按需绑定，读取后立即关闭。 </p>
     */
    @NonNull
    public static List<BluetoothDeviceSnapshot> getConnectedDevices() {
        if (!isEnabled() || !hasConnectPermission()) {
            return Collections.emptyList();
        }
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return Collections.emptyList();
        }
        return readConnectedDevices(adapter, true);
    }

    /**
     * 已配对设备列表
     */
    @NonNull
    public static List<BluetoothDeviceSnapshot> getBondedDevices() {
        if (!hasConnectPermission()) {
            return Collections.emptyList();
        }
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return Collections.emptyList();
        }
        return readBondedDevices(adapter, true);
    }

    /**
     * 设备是否支持经典蓝牙
     */
    public static boolean isBluetoothSupported() {
        return DeviceContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
                && DeviceContext.getBluetoothAdapter() != null;
    }

    /**
     * 设备是否支持 BLE
     */
    public static boolean isBleSupported() {
        return DeviceContext.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE);
    }

    /**
     * 当前适配器开关状态（轻量）
     */
    @NonNull
    public static BluetoothAdapterState getAdapterState() {
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return BluetoothAdapterState.UNKNOWN;
        }
        return readState(adapter);
    }

    /**
     * 是否具备蓝牙连接权限
     *
     * <p> API 31 以下视为已具备。 </p>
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
     */
    public static boolean hasScanPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        return PermissionInfo.isGranted(Manifest.permission.BLUETOOTH_SCAN);
    }

    @NonNull
    private static BluetoothSnapshot emptySnapshot(boolean bleSupported, boolean connectGranted) {
        return new BluetoothSnapshot(
                false,
                bleSupported,
                false,
                false,
                BluetoothAdapterState.UNKNOWN,
                "",
                connectGranted,
                Collections.<BluetoothDeviceSnapshot>emptyList(),
                Collections.<BluetoothDeviceSnapshot>emptyList()
        );
    }

    @NonNull
    private static BluetoothAdapterState readState(@NonNull BluetoothAdapter adapter) {
        try {
            return BluetoothAdapterState.fromAdapter(adapter.getState());
        } catch (SecurityException ignored) {
            return BluetoothAdapterState.UNKNOWN;
        }
    }

    @NonNull
    private static String readName(@NonNull BluetoothAdapter adapter, boolean connectGranted) {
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

    @NonNull
    private static List<BluetoothDeviceSnapshot> readBondedDevices(
            @NonNull BluetoothAdapter adapter,
            boolean connectGranted
    ) {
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
     * 常见的蓝牙协议配置 Profile 是否处于已连接
     * 
     * @param adapter 蓝牙适配器
     */
    private static boolean hasConnectedProfile(@NonNull BluetoothAdapter adapter) {
        try {
            for (int profile : CONNECTION_STATE_PROFILES) {
                if (adapter.getProfileConnectionState(profile) == BluetoothAdapter.STATE_CONNECTED) {
                    return true;
                }
            }
        } catch (SecurityException ignored) {
            return false;
        }
        return false;
    }

    /**
     * 读取已连接设备列表
     * 
     * @param adapter 蓝牙适配器
     * @param connectGranted 是否具备连接权限
     */
    @NonNull
    private static List<BluetoothDeviceSnapshot> readConnectedDevices(@NonNull BluetoothAdapter adapter, boolean connectGranted) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !connectGranted) {
            return Collections.emptyList();
        }

        Map<String, BluetoothDeviceSnapshot> merged = new LinkedHashMap<>();
        for (BluetoothDevice device : BluetoothLinks.devices()) {
            putDevice(merged, device);
        }
        for (BluetoothDevice device : readGattConnectedDevices()) {
            putDevice(merged, device);
        }
        for (int profile : CONNECTED_DEVICE_PROFILES) {
            for (BluetoothDevice device : readConnectedDevicesForProfile(adapter, profile)) {
                putDevice(merged, device);
            }
        }
        if (merged.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<>(merged.values());
    }

    /**
     * 读取 GATT 已连接设备列表
     */
    @NonNull
    private static List<BluetoothDevice> readGattConnectedDevices() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR2) {
            return Collections.emptyList();
        }
        try {
            BluetoothManager manager = DeviceContext.getSystemService(Context.BLUETOOTH_SERVICE);
            if (manager == null) {
                return Collections.emptyList();
            }
            List<BluetoothDevice> devices = manager.getConnectedDevices(BluetoothProfile.GATT);
            return devices != null ? devices : Collections.<BluetoothDevice>emptyList();
        } catch (SecurityException ignored) {
            return Collections.emptyList();
        }
    }

    /**
     * 短生命周期绑定 Profile，读取已连接设备后立即关闭
     * 
     * @param adapter 蓝牙适配器
     * @param profile 蓝牙协议配置 Profile
     */
    @NonNull
    private static List<BluetoothDevice> readConnectedDevicesForProfile(@NonNull final BluetoothAdapter adapter, final int profile) {
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<BluetoothProfile> proxyRef = new AtomicReference<>();
        final AtomicReference<List<BluetoothDevice>> devicesRef =
                new AtomicReference<>(Collections.<BluetoothDevice>emptyList());

        BluetoothProfile.ServiceListener listener = new BluetoothProfile.ServiceListener() {
            @Override
            public void onServiceConnected(int connectedProfile, BluetoothProfile proxy) {
                proxyRef.set(proxy);
                try {
                    List<BluetoothDevice> devices = proxy.getConnectedDevices();
                    if (devices != null) {
                        devicesRef.set(devices);
                    }
                } catch (SecurityException ignored) {
                    // ignore
                } finally {
                    latch.countDown();
                }
            }

            @Override
            public void onServiceDisconnected(int disconnectedProfile) {
                latch.countDown();
            }
        };

        boolean accepted;
        try {
            accepted = adapter.getProfileProxy(DeviceContext.getApplication(), listener, profile);
        } catch (SecurityException ignored) {
            return Collections.emptyList();
        }
        if (!accepted) {
            return Collections.emptyList();
        }

        try {
            latch.await(PROFILE_PROXY_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            BluetoothProfile proxy = proxyRef.get();
            if (proxy != null) {
                try {
                    adapter.closeProfileProxy(profile, proxy);
                } catch (Exception ignored) {
                    // ignore
                }
            }
        }
        return devicesRef.get();
    }

    /**
     * 将设备添加到目标映射中
     * 
     * @param target 目标映射
     * @param device 设备
     */
    private static void putDevice(@NonNull Map<String, BluetoothDeviceSnapshot> target, @Nullable BluetoothDevice device) {
        if (device == null) {
            return;
        }
        BluetoothDeviceSnapshot snapshot = toDeviceSnapshot(device);
        String key = snapshot.getAddress();
        if (key.isEmpty()) {
            key = snapshot.getName() + "@" + System.identityHashCode(device);
        }
        target.put(key, snapshot);
    }

    /**
     * 将蓝牙设备转换为设备快照
     * 
     * @param device 蓝牙设备
     * @return 设备快照
     */
    @NonNull
    private static BluetoothDeviceSnapshot toDeviceSnapshot(@Nullable BluetoothDevice device) {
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

    /**
     * 构建常见的蓝牙协议配置 Profile
     */
    private static int[] buildConnectionStateProfiles() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return new int[]{
                    BluetoothProfile.A2DP,
                    BluetoothProfile.HEADSET,
                    BluetoothProfile.HID_DEVICE
            };
        }
        return new int[]{
                BluetoothProfile.A2DP,
                BluetoothProfile.HEADSET
        };
    }

    /**
     * 构建用于枚举已连接设备的蓝牙协议配置 Profile
     */
    private static int[] buildConnectedDeviceProfiles() {
        return buildConnectionStateProfiles();
    }
}