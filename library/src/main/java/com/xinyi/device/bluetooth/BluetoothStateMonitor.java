package com.xinyi.device.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xinyi.device.DeviceContext;

/**
 * 蓝牙适配器状态监听器
 *
 * <p> 封装 {@link BluetoothAdapter#ACTION_STATE_CHANGED} </p>
 *
 * @author 新一
 * @date 2026/8/10 12:01
 */
public final class BluetoothStateMonitor {

    /**
     * 对外状态回调
     */
    private final BluetoothStateListener mListener;

    /**
     * 系统广播接收器；未注册时为 null
     */
    private BroadcastReceiver mReceiver;

    /**
     * @param listener 状态回调
     */
    public BluetoothStateMonitor(@NonNull BluetoothStateListener listener) {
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
                if (intent == null || !BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())) {
                    return;
                }
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                mListener.onBluetoothStateChanged(BluetoothAdapterState.fromAdapter(state));
            }
        };
        IntentFilter filter = new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
        ContextCompat.registerReceiver(
            DeviceContext.getApplication(),
            mReceiver,
            filter,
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
}