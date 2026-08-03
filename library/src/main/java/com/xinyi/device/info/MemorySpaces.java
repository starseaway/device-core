package com.xinyi.device.info;

/**
 * 设备内存快照
 *
 * <p> 描述系统内存的总量、已用、可用，以及由此衍生的占用比例与低内存状态。 </p>
 *
 * @author 新一
 * @date 2026/7/31 09:30
 */
public final class MemorySpaces {

    /**
     * 总量（字节）
     */
    private final long total;

    /**
     * 已用（字节）
     */
    private final long used;

    /**
     * 可用（字节）
     */
    private final long available;

    /**
     * 系统是否处于低内存状态
     */
    private final boolean lowMemory;

    /**
     * @param total      总量（字节）
     * @param used       已用（字节）
     * @param available  可用（字节）
     * @param lowMemory  是否处于低内存状态
     */
    public MemorySpaces(long total, long used, long available, boolean lowMemory) {
        this.total = total;
        this.used = used;
        this.available = available;
        this.lowMemory = lowMemory;
    }

    /**
     * @return 总量（字节）
     */
    public long getTotal() {
        return total;
    }

    /**
     * @return 已用（字节）
     */
    public long getUsed() {
        return used;
    }

    /**
     * @return 可用（字节）
     */
    public long getAvailable() {
        return available;
    }

    /**
     * @return 系统是否处于低内存状态
     */
    public boolean isLowMemory() {
        return lowMemory;
    }

    /**
     * 获取已用内存占比（整数，0~100）
     *
     * @return 已用占比
     */
    public int getUsagePercent() {
        if (total <= 0L) {
            return 0;
        }
        int percent = (int) ((used * 100.0) / total);
        if (percent < 0) {
            return 0;
        }
        return Math.min(percent, 100);
    }

    /**
     * 获取已用内存占比（浮点，0~100）
     *
     * @return 已用占比
     */
    public float getUsagePercentage() {
        if (total <= 0L) {
            return 0f;
        }
        return (float) (used * 100.0 / total);
    }

    /**
     * 判断可用内存是否低于指定字节阈值
     *
     * @param thresholdBytes 阈值字节数
     * @return true 表示可用内存偏低
     */
    public boolean isAvailableLow(long thresholdBytes) {
        return available < thresholdBytes;
    }

    /**
     * 判断可用内存占比是否低于指定百分比
     *
     * @param thresholdPercent 可用占比阈值，例如 10 表示 10%
     * @return true 表示可用内存偏低
     */
    public boolean isAvailableLowByPercent(float thresholdPercent) {
        if (total <= 0L) {
            return true;
        }
        float availablePercent = (float) (available * 100.0 / total);
        return availablePercent < thresholdPercent;
    }
}
