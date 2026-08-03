package com.xinyi.device.battery;

import android.os.BatteryManager;

/**
 * 电池充放电状态
 *
 * @author 新一
 * @date 2026/7/31 10:25
 */
public enum BatteryChargeStatus {

    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 充电中
     */
    CHARGING,

    /**
     * 放电中
     */
    DISCHARGING,

    /**
     * 未充电
     */
    NOT_CHARGING,

    /**
     * 已充满
     */
    FULL;

    /**
     * 将系统 {@link BatteryManager#EXTRA_STATUS} 映射为枚举
     *
     * @param statusExtra 系统状态常量
     */
    public static BatteryChargeStatus fromExtra(int statusExtra) {
        switch (statusExtra) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                return CHARGING;
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                return DISCHARGING;
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                return NOT_CHARGING;
            case BatteryManager.BATTERY_STATUS_FULL:
                return FULL;
            case BatteryManager.BATTERY_STATUS_UNKNOWN:
            default:
                return UNKNOWN;
        }
    }
}