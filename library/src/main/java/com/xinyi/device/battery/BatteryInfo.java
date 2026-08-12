package com.xinyi.device.battery;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xinyi.device.DeviceContext;

/**
 * 电池信息查询
 *
 * @author 新一
 * @date 2026/7/31 10:14
 */
public final class BatteryInfo {

    /**
     * 读取当前电池状态快照
     */
    @NonNull
    public static BatterySnapshot getBatterySnapshot() {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = ContextCompat.registerReceiver(
            DeviceContext.getApplication(),
            null,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        );

        int level = readCapacityPercent();
        BatteryHealth health = BatteryHealth.UNKNOWN;
        BatteryChargeStatus chargeStatus = BatteryChargeStatus.UNKNOWN;
        int plugged = 0;
        int voltageMv = -1;
        int temperatureTenths = -1;
        String technology = "";

        if (batteryStatus != null) {
            if (level < 0) {
                int rawLevel = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (rawLevel >= 0 && scale > 0) {
                    level = Math.round(rawLevel * 100f / scale);
                }
            }
            health = BatteryHealth.fromExtra(
                    batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            );
            chargeStatus = BatteryChargeStatus.fromExtra(
                    batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            );
            plugged = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            voltageMv = batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
            temperatureTenths = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            String tech = batteryStatus.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
            if (tech != null) {
                technology = tech;
            }
        }

        return new BatterySnapshot(
                level,
                health,
                chargeStatus,
                plugged,
                voltageMv,
                temperatureTenths,
                technology
        );
    }

    /**
     * 获取电池电量百分比
     *
     * @return 0~100；不可用时返回 -1
     */
    public static int getBatteryLevel() {
        return getBatterySnapshot().getLevel();
    }

    /**
     * 获取电池健康状态
     */
    public static BatteryHealth getBatteryHealth() {
        return getBatterySnapshot().getHealth();
    }

    /**
     * 获取充放电状态
     */
    public static BatteryChargeStatus getChargeStatus() {
        return getBatterySnapshot().getChargeStatus();
    }

    /**
     * 是否正在充电或已充满
     *
     * @return true 表示充电中或已充满
     */
    public static boolean isCharging() {
        return getBatterySnapshot().isCharging();
    }

    /**
     * 获取电池电压（毫伏）
     *
     * @return 电压；不可用时返回 -1
     */
    public static int getBatteryVoltage() {
        return getBatterySnapshot().getVoltageMv();
    }

    /**
     * 获取电池温度原始值（十分之一摄氏度）
     *
     * @return 温度原始值；不可用时返回 -1
     */
    public static int getBatteryTemperatureTenths() {
        return getBatterySnapshot().getTemperatureTenths();
    }

    /**
     * 获取电池温度（摄氏度）
     *
     * @return 温度；不可用时返回 {@link Float#NaN}
     */
    public static float getBatteryTemperatureCelsius() {
        return getBatterySnapshot().getTemperatureCelsius();
    }

    /**
     * 通过 {@link BatteryManager} 属性读取电量百分比
     *
     * @return 0~100；不可用时返回 -1
     */
    private static int readCapacityPercent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            BatteryManager batteryManager = DeviceContext.getBatteryManager();
            if (batteryManager != null) {
                int capacity = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                return capacity >= 0 ? capacity : -1;
            }
        }
        return -1;
    }
}