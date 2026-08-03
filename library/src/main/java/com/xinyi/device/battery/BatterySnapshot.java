package com.xinyi.device.battery;

/**
 * 电池状态快照
 *
 * @author 新一
 * @date 2026/7/31 10:10
 */
public final class BatterySnapshot {

    /**
     * 电量百分比（0~100）；不可用时为 -1
     */
    private final int level;

    /**
     * 健康状态
     */
    private final BatteryHealth health;

    /**
     * 充放电状态
     */
    private final BatteryChargeStatus chargeStatus;

    /**
     * 供电来源（{@link android.os.BatteryManager} PLUGGED 常量，0 表示未接电源）
     */
    private final int plugged;

    /**
     * 电压（毫伏）；不可用时为 -1
     */
    private final int voltageMv;

    /**
     * 温度原始值（十分之一 ℃）；不可用时为 -1
     */
    private final int temperatureTenths;

    /**
     * 电池技术描述；不可用时为空字符串
     */
    private final String technology;

    /**
     * 构造函数
     */
    public BatterySnapshot(
            int level,
            BatteryHealth health,
            BatteryChargeStatus chargeStatus,
            int plugged,
            int voltageMv,
            int temperatureTenths,
            String technology
    ) {
        this.level = level;
        this.health = health != null ? health : BatteryHealth.UNKNOWN;
        this.chargeStatus = chargeStatus != null ? chargeStatus : BatteryChargeStatus.UNKNOWN;
        this.plugged = plugged;
        this.voltageMv = voltageMv;
        this.temperatureTenths = temperatureTenths;
        this.technology = technology != null ? technology : "";
    }

    public int getLevel() {
        return level;
    }

    public BatteryHealth getHealth() {
        return health;
    }

    public BatteryChargeStatus getChargeStatus() {
        return chargeStatus;
    }

    /**
     * 是否正在充电或已充满
     */
    public boolean isCharging() {
        return chargeStatus == BatteryChargeStatus.CHARGING
                || chargeStatus == BatteryChargeStatus.FULL;
    }

    public boolean isPlugged() {
        return plugged > 0;
    }

    public int getPlugged() {
        return plugged;
    }

    public int getVoltageMv() {
        return voltageMv;
    }

    /**
     * 获取温度（℃），不可用时为 {@link Float#NaN}
     */
    public float getTemperatureCelsius() {
        if (temperatureTenths < 0) {
            return Float.NaN;
        }
        return temperatureTenths / 10f;
    }

    public int getTemperatureTenths() {
        return temperatureTenths;
    }

    public String getTechnology() {
        return technology;
    }
}
