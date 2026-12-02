package com.xinyi.device.bluetooth;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadset;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xinyi.device.DeviceContext;

import java.util.List;

/**
 * 蓝牙连接状态监听器
 *
 * <p>
 *   仅注册系统广播，不长期占用 Profile Proxy。
 *   回调时再按需读取连接设备列表。
 * </p>
 *
 * @author 新一
 * @date 2026/8/12 10:40
 */
public final class BluetoothConnectionMonitor {

    /**
     * HID Device Profile 连接状态广播
     *
     * <p> 等价于 {@code BluetoothHidDevice.ACTION_CONNECTION_STATE_CHANGED}（API 28+） </p>
     */
    private static final String ACTION_HID_DEVICE_CONNECTION_STATE_CHANGED =
            "android.bluetooth.hiddevice.profile.action.CONNECTION_STATE_CHANGED";

    /**
     * 对外连接回调
     */
    private final BluetoothConnectionListener mListener;

    /**
     * 系统广播接收器；未注册时为 null
     */
    private BroadcastReceiver mReceiver;

    /**
     * @param listener 连接回调
     */
    public BluetoothConnectionMonitor(@NonNull BluetoothConnectionListener listener) {
        this.mListener = listener;
    }

    /**
     * 注册监听
     */
    public void register() {
        if (mReceiver != null) {
            return;
        }
        mReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || intent.getAction() == null) {
                    return;
                }
                if (!isConnectionAction(intent.getAction())) {
                    return;
                }
                // 先更新本次链路事件，避免 Profile 枚举覆盖 SPP 的连接结果。
                BluetoothLinks.update(intent);
                List<BluetoothDeviceSnapshot> devices = BluetoothInfo.getConnectedDevices();
                boolean connected = !devices.isEmpty() || BluetoothInfo.isConnected();
                mListener.onBluetoothConnectionChanged(connected, devices);
            }
        };
        ContextCompat.registerReceiver(
            DeviceContext.getApplication(),
            mReceiver,
            createConnectionIntentFilter(),
            ContextCompat.RECEIVER_EXPORTED
        );
    }

    /**
     * 取消注册
     */
    public void unregister() {
        if (mReceiver == null) {
            return;
        }
        DeviceContext.getApplication().unregisterReceiver(mReceiver);
        mReceiver = null;
    }

    /**
     * @return 是否已注册
     */
    public boolean isRegistered() {
        return mReceiver != null;
    }

    /**
     * 构建连接相关广播过滤器
     */
    @NonNull
    private static IntentFilter createConnectionIntentFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        filter.addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED);
        filter.addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // HID：键鼠 / 手柄等输入设备连接状态变化
            filter.addAction(ACTION_HID_DEVICE_CONNECTION_STATE_CHANGED);
        }
        return filter;
    }

    /**
     * 判断是否为连接状态改变的广播
     *
     * @param action 广播动作
     */
    private static boolean isConnectionAction(@NonNull String action) {
        if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action)
                || BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action)
                || BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED.equals(action)
                || BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED.equals(action)) {
            return true;
        }
        return ACTION_HID_DEVICE_CONNECTION_STATE_CHANGED.equals(action);
    }
}