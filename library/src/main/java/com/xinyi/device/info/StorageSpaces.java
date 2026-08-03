package com.xinyi.device.info;

import android.app.usage.StorageStatsManager;

/**
 * 设备主存储空间快照
 *
 * <p> 描述主存储的总量、已用、可用，以及由此衍生的占用比例与充足状态。 </p>
 *
 * @author 新一
 * @date 2026/7/31 09:10
 */
public final class StorageSpaces {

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
     * 是否来自系统 {@link StorageStatsManager}
     */
    private final boolean fromStatsManager;

    /**
     * @param total            总量（字节）
     * @param used             已用（字节）
     * @param available        可用（字节）
     * @param fromStatsManager 是否来自系统存储统计
     */
    public StorageSpaces(long total, long used, long available, boolean fromStatsManager) {
        this.total = total;
        this.used = used;
        this.available = available;
        this.fromStatsManager = fromStatsManager;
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
     * @return 是否来自 {@link StorageStatsManager}
     */
    public boolean isFromStatsManager() {
        return fromStatsManager;
    }

    /**
     * 获取对外呈现的存储总量
     *
     * <p> 在系统统计可用时取真实总量，否则映射为常见标称容量。 </p>
     *
     * @return 总量（字节）
     */
    public long getDisplayTotal() {
        return fromStatsManager ? total : StorageInfo.roundToNominalStorageSize(total);
    }

    /**
     * 获取已用空间占比（整数，0~100）
     *
     * @return 已用占比
     */
    public int getUsagePercent() {
        long displayTotal = getDisplayTotal();
        if (displayTotal <= 0L) {
            return 0;
        }
        int percent = (int) ((used * 100.0) / displayTotal);
        if (percent < 0) {
            return 0;
        }
        return Math.min(percent, 100);
    }

    /**
     * 获取已用空间占比（浮点，0~100）
     *
     * @return 已用占比
     */
    public float getUsagePercentage() {
        long displayTotal = getDisplayTotal();
        if (displayTotal <= 0L) {
            return 0f;
        }
        return (float) (used * 100.0 / displayTotal);
    }

    /**
     * 判断存储空间是否充足（可用空间占比不低于 {@link StorageInfo#STORAGE_LOW_RATIO}）
     *
     * @return true 表示充足
     */
    public boolean isSufficient() {
        return isSufficient(StorageInfo.STORAGE_LOW_RATIO);
    }

    /**
     * 判断存储空间是否充足
     *
     * @param lowRatio 可用空间低于总量该比例时判定为不足，例如 0.1 表示 10%
     * @return true 表示充足
     */
    public boolean isSufficient(double lowRatio) {
        long displayTotal = getDisplayTotal();
        return displayTotal > 0L && (available * 1.0 / displayTotal) >= lowRatio;
    }

    /**
     * 格式化已用空间
     *
     * @return SI 单位文案
     */
    public String getFormattedUsed() {
        return StorageInfo.formatUsedSize(used);
    }

    /**
     * 格式化对外呈现的总容量
     *
     * @return SI 单位文案
     */
    public String getFormattedTotal() {
        return StorageInfo.formatTotalSize(getDisplayTotal());
    }
}
