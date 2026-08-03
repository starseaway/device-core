package com.xinyi.device.thermal;

/**
 * 设备热状态快照
 *
 * @author 新一
 * @date 2026/7/31 13:39
 */
public final class ThermalSnapshot {

    /**
     * 热状态
     */
    private final ThermalStatus status;

    /**
     * 当前设备是否支持热状态 API
     */
    private final boolean supported;

    /**
     * 构造函数
     *
     * @param status 热状态
     * @param supported 当前设备是否支持热状态 API
     */
    public ThermalSnapshot(ThermalStatus status, boolean supported) {
        this.status = status != null ? status : ThermalStatus.UNSUPPORTED;
        this.supported = supported;
    }

    public ThermalStatus getStatus() {
        return status;
    }

    public boolean isSupported() {
        return supported;
    }

    /**
     * 是否处于需要关注的热压力（中等及以上）
     *
     * @return true 表示热压力偏高
     */
    public boolean isElevated() {
        switch (status) {
            case MODERATE:
            case SEVERE:
            case CRITICAL:
            case EMERGENCY:
            case SHUTDOWN:
                return true;
            default:
                return false;
        }
    }
}
