package com.xinyi.device.time;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xinyi.device.DeviceContext;

/**
 * 系统时间分钟跳动监听器
 *
 * @author 新一
 * @date 2026/7/31 15:10
 */
public final class TimeTickMonitor {

    /**
     * 对外分钟跳动回调
     */
    private final TimeTickListener mListener;

    /**
     * 系统广播接收器；未注册时为 null
     */
    private BroadcastReceiver mReceiver;

    /**
     * 构造函数
     *
     * @param listener 分钟跳动回调
     */
    public TimeTickMonitor(@NonNull TimeTickListener listener) {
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
                if (intent == null || !Intent.ACTION_TIME_TICK.equals(intent.getAction())) {
                    return;
                }
                mListener.onTimeTick();
            }
        };
        IntentFilter filter = new IntentFilter(Intent.ACTION_TIME_TICK);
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