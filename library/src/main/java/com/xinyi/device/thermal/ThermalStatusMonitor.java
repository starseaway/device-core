package com.xinyi.device.thermal;

import android.os.Build;
import android.os.PowerManager;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.xinyi.device.DeviceContext;

import java.util.concurrent.Executor;

/**
 * 热状态监听器
 *
 * <p> 基于 {@link PowerManager.OnThermalStatusChangedListener}，仅 Android 10 及以上可用 </p>
 *
 * @author 新一
 * @date 2026/7/31 14:30
 */
public final class ThermalStatusMonitor {

    /**
     * 对外热状态回调
     */
    private final ThermalStatusListener mListener;

    /**
     * 回调执行器
     */
    private final Executor mExecutor;

    /**
     * 系统热状态监听器；未注册时为 null
     */
    private PowerManager.OnThermalStatusChangedListener mPlatformListener;

    /**
     * 是否已向系统注册
     */
    private boolean mRegistered;

    /**
     * 构造函数
     *
     * @param listener 热状态回调
     */
    public ThermalStatusMonitor(@NonNull ThermalStatusListener listener) {
        this(listener, new Executor() {
            @Override
            public void execute(@NonNull Runnable command) {
                command.run();
            }
        });
    }

    /**
     * @param listener 热状态回调
     * @param executor 回调执行器
     */
    public ThermalStatusMonitor(@NonNull ThermalStatusListener listener, @NonNull Executor executor) {
        this.mListener = listener;
        this.mExecutor = executor;
    }

    /**
     * 注册热状态监听
     *
     * <p> 重复调用安全；系统不支持时直接忽略。 </p>
     */
    public void register() {
        if (mRegistered || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        registerInternal();
    }

    /**
     * 取消注册
     *
     * <p> 重复调用安全。 </p>
     */
    public void unregister() {
        if (!mRegistered || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        unregisterInternal();
    }

    /**
     * @return 是否已注册
     */
    public boolean isRegistered() {
        return mRegistered;
    }

    /**
     * 实际向系统注册热状态监听（Android 10 及以上）
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private void registerInternal() {
        PowerManager powerManager = DeviceContext.getPowerManager();
        if (powerManager == null) {
            return;
        }
        mPlatformListener = status -> mListener.onThermalStatusChanged(ThermalStatus.fromPowerManager(status));
        powerManager.addThermalStatusListener(mExecutor, mPlatformListener);
        mRegistered = true;
    }

    /**
     * 实际向系统取消热状态监听（Android 10 及以上）
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private void unregisterInternal() {
        PowerManager powerManager = DeviceContext.getPowerManager();
        if (powerManager != null && mPlatformListener != null) {
            powerManager.removeThermalStatusListener(mPlatformListener);
        }
        mPlatformListener = null;
        mRegistered = false;
    }
}