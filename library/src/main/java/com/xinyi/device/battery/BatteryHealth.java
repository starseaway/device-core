package com.xinyi.device.battery;

import android.os.BatteryManager;

/**
 * 电池健康状态
 *
 * @author 新一
 * @date 2026/7/31 10:18
 */
public enum BatteryHealth {

    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 良好
     */
    GOOD,

    /**
     * 过热
     */
    OVERHEAT,

    /**
     * 损坏
     */
    DEAD,

    /**
     * 过压
     */
    OVER_VOLTAGE,

    /**
     * 未指定故障
     */
    FAILURE,

    /**
     * 过冷
     */
    COLD;

    /**
     * 将系统 {@link BatteryManager#EXTRA_HEALTH} 映射为枚举
     *
     * @param healthExtra 系统健康常量
     */
    public static BatteryHealth fromExtra(int healthExtra) {
        switch (healthExtra) {
            case BatteryManager.BATTERY_HEALTH_GOOD:
                return GOOD;
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:
                return OVERHEAT;
            case BatteryManager.BATTERY_HEALTH_DEAD:
                return DEAD;
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:
                return OVER_VOLTAGE;
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:
                return FAILURE;
            case BatteryManager.BATTERY_HEALTH_COLD:
                return COLD;
            case BatteryManager.BATTERY_HEALTH_UNKNOWN:
            default:
                return UNKNOWN;
        }
    }
}