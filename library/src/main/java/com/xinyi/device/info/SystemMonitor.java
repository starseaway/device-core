package com.xinyi.device.info;

import com.xinyi.device.battery.BatteryInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统信息聚合入口
 *
 * <p>
 *   历史兼容门面。新代码请直接使用 {@link CpuInfo}、{@link MemoryInfo}、
 *   {@link StorageInfo}、{@link BatteryInfo} 等分域 API。
 * </p>
 *
 * @author 新一
 * @date 2025/4/3 11:27
 * @deprecated 请使用分域 Info / Snapshot API
 */
@Deprecated
public final class SystemMonitor {

    private SystemMonitor() { }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuUsage()}
     */
    @Deprecated
    public static float getCpuUsage() {
        return CpuInfo.getCpuUsage();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuCoreCount()}
     */
    @Deprecated
    public static int getCpuCoreCount() {
        return CpuInfo.getCpuCoreCount();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuAbi()}
     */
    @Deprecated
    public static String getCpuAbi() {
        return CpuInfo.getCpuAbi();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuModel()}
     */
    @Deprecated
    public static String getCpuModel() {
        return CpuInfo.getCpuModel();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuMaxFrequency()}
     */
    @Deprecated
    public static long getCpuMaxFrequency() {
        return CpuInfo.getCpuMaxFrequency();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuMinFrequency()}
     */
    @Deprecated
    public static long getCpuMinFrequency() {
        return CpuInfo.getCpuMinFrequency();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getCpuCurrentFrequency()}
     */
    @Deprecated
    public static long getCpuCurrentFrequency() {
        return CpuInfo.getCpuCurrentFrequency();
    }

    /**
     * @deprecated 请使用 {@link BatteryInfo#getBatteryLevel()}
     */
    @Deprecated
    public static int getBatteryLevel() {
        return BatteryInfo.getBatteryLevel();
    }

    /**
     * @deprecated 请使用 {@link BatteryInfo#isCharging()}
     */
    @Deprecated
    public static boolean isCharging() {
        return BatteryInfo.isCharging();
    }

    /**
     * @deprecated 请使用 {@link BatteryInfo#getBatteryVoltage()}
     */
    @Deprecated
    public static int getBatteryVoltage() {
        return BatteryInfo.getBatteryVoltage();
    }

    /**
     * 电池温度原始值（十分之一摄氏度）
     *
     * @deprecated 请使用 {@link BatteryInfo#getBatteryTemperatureTenths()}
     */
    @Deprecated
    public static int getBatteryTemperature() {
        return BatteryInfo.getBatteryTemperatureTenths();
    }

    /**
     * @deprecated 请使用 {@link CpuInfo#getSystemLoadAverage()}
     */
    @Deprecated
    public static float[] getSystemLoadAverage() {
        return CpuInfo.getSystemLoadAverage();
    }

    /**
     * @deprecated 请分别读取各分域 Info，避免弱类型 Map
     */
    @Deprecated
    public static Map<String, Object> getSystemSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("cpuUsage", CpuInfo.getCpuUsage());
        summary.put("cpuCoreCount", CpuInfo.getCpuCoreCount());
        summary.put("cpuAbi", CpuInfo.getCpuAbi());
        summary.put("cpuModel", CpuInfo.getCpuModel());
        summary.put("cpuMaxFreq", CpuInfo.getCpuMaxFrequency());
        summary.put("cpuMinFreq", CpuInfo.getCpuMinFrequency());
        summary.put("cpuCurrentFreq", CpuInfo.getCpuCurrentFrequency());
        summary.put("batteryLevel", BatteryInfo.getBatteryLevel());
        summary.put("isCharging", BatteryInfo.isCharging());
        summary.put("batteryVoltage", BatteryInfo.getBatteryVoltage());
        summary.put("batteryTemperature", BatteryInfo.getBatteryTemperatureTenths());
        summary.put("systemLoadAverage", CpuInfo.getSystemLoadAverage());
        return summary;
    }
}
