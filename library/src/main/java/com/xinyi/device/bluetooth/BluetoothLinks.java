package com.xinyi.device.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 蓝牙 ACL 链路记录
 *
 * <p> 按需监听连接变化，为 SPP 等经典蓝牙连接提供查询依据。</p>
 *
 * @author 新一
 * @date 2026/12/2 15:21
 */
final class BluetoothLinks {

    /**
     * 当前已连接的设备，按地址去重
     */
    private static final Map<String, BluetoothDevice> DEVICES = new LinkedHashMap<>();

    /**
     * 已注册的链路广播接收器
     */
    private static BroadcastReceiver receiver;

    private BluetoothLinks() { }

    /**
     * 注册应用运行期间的链路监听
     *
     * @param context 应用上下文
     */
    static synchronized void init(@NonNull Context context) {
        if (receiver != null) {
            return;
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);

        BroadcastReceiver listener = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                synchronized (BluetoothLinks.class) {
                    // 停止或重新开启后，忽略旧接收器已排队的广播。
                    if (receiver == this) {
                        update(intent);
                    }
                }
            }
        };
        ContextCompat.registerReceiver(context.getApplicationContext(), listener,
                filter, ContextCompat.RECEIVER_EXPORTED);
        receiver = listener;
    }

    /**
     * 注销追踪广播并清空链路记录
     *
     * @param context 应用上下文
     */
    static synchronized void stop(@NonNull Context context) {
        if (receiver == null) {
            return;
        }
        context.getApplicationContext().unregisterReceiver(receiver);
        receiver = null;
        DEVICES.clear();
    }

    /**
     * 更新设备链路记录
     *
     * @param intent 系统蓝牙广播
     */
    @SuppressWarnings("deprecation")
    static synchronized void update(@NonNull Intent intent) {
        if (receiver == null) {
            return;
        }
        String action = intent.getAction();
        if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
            int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
            boolean turningOff = state == BluetoothAdapter.STATE_TURNING_OFF;
            boolean switchedOff = state == BluetoothAdapter.STATE_OFF;
            if (turningOff || switchedOff) {
                DEVICES.clear();
            }
            return;
        }

        boolean connected = BluetoothDevice.ACTION_ACL_CONNECTED.equals(action);
        boolean disconnected = BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action);
        if (!connected && !disconnected) {
            return;
        }
        BluetoothDevice device;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
        } else {
            device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        }
        if (device == null) {
            return;
        }

        try {
            String address = device.getAddress();
            if (connected) {
                DEVICES.put(address, device);
            } else {
                DEVICES.remove(address);
            }
        } catch (SecurityException ignored) {
            // 连接权限可能在广播送达前被撤回。
        }
    }

    /**
     * 是否存在已记录的链路
     *
     * @return 至少一台设备已连接时返回 true
     */
    static synchronized boolean isConnected() {
        return !DEVICES.isEmpty();
    }

    /**
     * 获取已连接设备副本
     *
     * @return 当前链路中的设备列表
     */
    @NonNull
    static synchronized List<BluetoothDevice> devices() {
        return new ArrayList<>(DEVICES.values());
    }
}