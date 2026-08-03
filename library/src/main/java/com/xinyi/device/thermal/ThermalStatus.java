package com.xinyi.device.thermal;

import android.os.Build;
import android.os.PowerManager;

import androidx.annotation.RequiresApi;

/**
 * 设备热状态
 *
 * <p> 对应 {@link PowerManager} 热状态常量；低版本不支持时使用 {@link #UNSUPPORTED} </p>
 *
 * @author 新一
 * @date 2026/7/31 13:43
 */
public enum ThermalStatus {

    /**
     * 当前系统不支持热状态 API
     */
    UNSUPPORTED,

    /**
     * 无压力
     */
    NONE,

    /**
     * 轻微
     */
    LIGHT,

    /**
     * 中等
     */
    MODERATE,

    /**
     * 严重
     */
    SEVERE,

    /**
     * 危急
     */
    CRITICAL,

    /**
     * 紧急
     */
    EMERGENCY,

    /**
     * 即将关机
     */
    SHUTDOWN;

    /**
     * 将系统热状态常量映射为枚举
     *
     * @param status {@link PowerManager} 热状态
     * @return 热状态枚举
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    public static ThermalStatus fromPowerManager(int status) {
        switch (status) {
            case PowerManager.THERMAL_STATUS_NONE:
                return NONE;
            case PowerManager.THERMAL_STATUS_LIGHT:
                return LIGHT;
            case PowerManager.THERMAL_STATUS_MODERATE:
                return MODERATE;
            case PowerManager.THERMAL_STATUS_SEVERE:
                return SEVERE;
            case PowerManager.THERMAL_STATUS_CRITICAL:
                return CRITICAL;
            case PowerManager.THERMAL_STATUS_EMERGENCY:
                return EMERGENCY;
            case PowerManager.THERMAL_STATUS_SHUTDOWN:
                return SHUTDOWN;
            default:
                return UNSUPPORTED;
        }
    }
}