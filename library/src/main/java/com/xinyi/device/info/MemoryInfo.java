package com.xinyi.device.info;

import android.app.ActivityManager;
import android.text.format.Formatter;

import com.xinyi.device.DeviceContext;

/**
 * 内存信息获取
 *
 * <p>
 *   提供设备内存的查询与低内存判断能力。
 *   推荐通过 {@link #getMemorySpaces()} 获取完整快照。
 * </p>
 *
 * @author 新一
 * @date 2025/8/19 15:19
 */
public final class MemoryInfo {

    private MemoryInfo() {
    }

    /**
     * 读取当前内存快照
     *
     * @return 内存快照
     */
    public static MemorySpaces getMemorySpaces() {
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        DeviceContext.getActivityManager().getMemoryInfo(memoryInfo);
        long total = memoryInfo.totalMem;
        long available = memoryInfo.availMem;
        long used = Math.max(0L, total - available);
        return new MemorySpaces(total, used, available, memoryInfo.lowMemory);
    }

    /**
     * 获取当前可用内存，单位字节
     *
     * @return 可用内存，单位Byte
     */
    public static long getAvailableMemorySize() {
        return getMemorySpaces().getAvailable();
    }

    /**
     * 获取当前可用内存（格式化为可读单位）
     *
     * @return 可用内存字符串，例如 "123 MB"
     */
    public static String getAvailableMemory() {
        return Formatter.formatFileSize(DeviceContext.getApplication(), getAvailableMemorySize());
    }

    /**
     * 获取设备总内存，单位字节
     *
     * @return 总内存，单位Byte
     */
    public static long getTotalMemorySize() {
        return getMemorySpaces().getTotal();
    }

    /**
     * 获取设备总内存（格式化为可读单位）
     *
     * @return 总内存字符串，例如 "2 GB"
     */
    public static String getTotalMemory() {
        return Formatter.formatFileSize(DeviceContext.getApplication(), getTotalMemorySize());
    }

    /**
     * 获取已用内存，单位字节
     *
     * @return 已用内存，单位Byte
     */
    public static long getUsedMemorySize() {
        return getMemorySpaces().getUsed();
    }

    /**
     * 获取已用内存（格式化为可读单位）
     *
     * @return 已用内存字符串，例如 "512 MB"
     */
    public static String getUsedMemory() {
        return Formatter.formatFileSize(DeviceContext.getApplication(), getUsedMemorySize());
    }

    /**
     * 获取当前内存使用百分比
     *
     * @return 已用内存占总内存百分比，0~100
     */
    public static float getMemoryUsagePercentage() {
        return getMemorySpaces().getUsagePercentage();
    }

    /**
     * 判断可用内存是否低于指定字节阈值
     *
     * @param thresholdBytes 阈值字节数
     * @return true 表示可用内存低于阈值
     */
    public static boolean isMemoryLow(long thresholdBytes) {
        return getMemorySpaces().isAvailableLow(thresholdBytes);
    }

    /**
     * 判断可用内存是否低于指定百分比
     *
     * @param thresholdPercent 阈值百分比，例如 10 表示 10%
     * @return true 表示可用内存低于阈值
     */
    public static boolean isMemoryLowByPercent(float thresholdPercent) {
        return getMemorySpaces().isAvailableLowByPercent(thresholdPercent);
    }

    /**
     * 获取应用占用内存，单位字节
     *
     * @return 当前应用占用的内存
     */
    public static long getAppMemoryUsage() {
        ActivityManager activityManager = DeviceContext.getActivityManager();
        int pid = android.os.Process.myPid();
        android.os.Debug.MemoryInfo[] memoryInfoArray = activityManager.getProcessMemoryInfo(new int[]{pid});
        return memoryInfoArray[0].getTotalPss() * 1024L;
    }

    /**
     * 获取应用占用内存（格式化为可读单位）
     *
     * @return 当前应用占用内存字符串
     */
    public static String getAppMemoryUsageFormatted() {
        return Formatter.formatFileSize(DeviceContext.getApplication(), getAppMemoryUsage());
    }
}
