package com.xinyi.device.info;

import android.app.usage.StorageStatsManager;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.text.format.Formatter;

import com.xinyi.device.DeviceContext;

import java.io.File;
import java.util.Locale;

/**
 * 设备存储空间的相关信息获取
 *
 * <p> 用于获取设备存储空间信息及判断存储状态，提供内部存储和外部存储的可用空间、总空间等功能 </p>
 *
 * <p>
 *   内部存储（Internal Storage）：设备自带的私有存储空间，通常在 /data/data/ 下。
 *   应用可以自由读写，但数据仅限该应用使用，卸载应用时会被清空。
 * </p>
 *
 * <p>
 *   外部存储（External Storage）：用户可访问的公共存储空间，例如 SD 卡或设备自带的共享存储。
 *   应用可以读写，但在 Android 6.0 及以上需要动态权限。
 *   外部存储可能被卸载或移除，所以在操作前最好先检查是否可用。
 * </p>
 *
 * <p>
 *   另提供设备主存储的统一读取与容量换算能力，用于描述整体存储占用与余量状态。
 * </p>
 *
 * @author 新一
 * @date 2025/8/19 15:04
 */
public class StorageInfo {

    /**
     * 可用空间低于总量的 10% 时判定为不足
     */
    public static final double STORAGE_LOW_RATIO = 0.1;

    /**
     * 按 SI（十进制）换算时的 1GB 字节数
     */
    public static final double BYTES_PER_GB = 1_000_000_000.0;

    /**
     * 读取设备主存储空间信息
     *
     * <p> 优先采用系统存储统计，不可用时回退至分区统计。 </p>
     *
     * @return 主存储空间快照
     */
    public static StorageSpaces getDeviceStorageSpaces() {
        return getDeviceStorageSpaces(DeviceContext.getApplication());
    }

    /**
     * 读取设备主存储空间信息
     *
     * @param context Context
     * @return 主存储空间快照
     */
    public static StorageSpaces getDeviceStorageSpaces(Context context) {
        if (context == null) {
            context = DeviceContext.getApplication();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                StorageStatsManager statsManager = context.getSystemService(StorageStatsManager.class);
                if (statsManager != null) {
                    java.util.UUID uuid = StorageManager.UUID_DEFAULT;
                    long total = statsManager.getTotalBytes(uuid);
                    long available = statsManager.getFreeBytes(uuid);
                    if (total > 0L) {
                        long used = Math.max(0L, total - available);
                        return new StorageSpaces(
                                total,
                                used,
                                Math.max(0L, available),
                                true
                        );
                    }
                }
            } catch (Exception ignored) {
                // StorageStatsManager 不可用时回退
            }
        }

        if (isExternalStorageAvailable()) {
            return new StorageSpaces(
                    getExternalTotalSpace(),
                    Math.max(0L, getExternalUsedSpace()),
                    Math.max(0L, getExternalAvailableSpace()),
                    false
            );
        }
        return new StorageSpaces(
                getInternalTotalSpace(),
                Math.max(0L, getInternalUsedSpace()),
                Math.max(0L, getInternalAvailableSpace()),
                false
        );
    }

    /**
     * 将实际容量映射为常见标称容量
     *
     * @param size 实际容量（字节）
     * @return 标称容量（字节）
     */
    public static long roundToNominalStorageSize(long size) {
        if (size <= 0L) {
            return 0L;
        }
        long value = 1L;
        long power = 1L;
        while (value * power < size) {
            value = value << 1;
            if (value > 512L) {
                value = 1L;
                power *= 1000L;
            }
        }
        return value * power;
    }

    /**
     * 按 SI 单位格式化已用空间
     *
     * @param bytes 字节数
     * @return 格式化结果
     */
    public static String formatUsedSize(long bytes) {
        return String.format(Locale.getDefault(), "%.2fGB", bytes / BYTES_PER_GB);
    }

    /**
     * 按 SI 单位格式化总容量
     *
     * @param bytes 字节数
     * @return 格式化结果
     */
    public static String formatTotalSize(long bytes) {
        return String.format(Locale.getDefault(), "%dGB", Math.round(bytes / BYTES_PER_GB));
    }

    /**
     * 获取设备主存储已用占比（整数，0~100）
     *
     * @return 已用占比
     */
    public static int getDeviceStorageUsagePercent() {
        return getDeviceStorageSpaces().getUsagePercent();
    }

    /**
     * 获取设备主存储已用占比（浮点，0~100）
     *
     * @return 已用占比
     */
    public static float getDeviceStorageUsagePercentage() {
        return getDeviceStorageSpaces().getUsagePercentage();
    }

    /**
     * 判断设备主存储是否充足（可用空间占比不低于 {@link #STORAGE_LOW_RATIO}）
     *
     * @return true 表示充足
     */
    public static boolean isDeviceStorageSufficient() {
        return getDeviceStorageSpaces().isSufficient();
    }

    /**
     * 获取内部存储总空间（字节）
     *
     * @return 内部存储总空间，单位字节
     */
    public static long getInternalTotalSpace() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        return totalBlocks * blockSize;
    }

    /**
     * 获取内部存储可用空间（字节）
     *
     * @return 内部存储可用空间，单位字节
     */
    public static long getInternalAvailableSpace() {
        File path = Environment.getDataDirectory();
        StatFs stat = new StatFs(path.getPath());
        long blockSize = stat.getBlockSizeLong();
        long availableBlocks = stat.getAvailableBlocksLong();
        return availableBlocks * blockSize;
    }

    /**
     * 判断外部存储是否可用
     *
     * @return 是否可用
     */
    public static boolean isExternalStorageAvailable() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    /**
     * 获取外部存储总空间（字节）
     *
     * @return 外部存储总空间，单位字节，若不可用则返回 -1
     */
    public static long getExternalTotalSpace() {
        if (isExternalStorageAvailable()) {
            File path = Environment.getExternalStorageDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSizeLong();
            long totalBlocks = stat.getBlockCountLong();
            return totalBlocks * blockSize;
        } else {
            return -1;
        }
    }

    /**
     * 获取外部存储可用空间（字节）
     *
     * @return 外部存储可用空间，单位字节，若不可用则返回 -1
     */
    public static long getExternalAvailableSpace() {
        if (isExternalStorageAvailable()) {
            File path = Environment.getExternalStorageDirectory();
            StatFs stat = new StatFs(path.getPath());
            long blockSize = stat.getBlockSizeLong();
            long availableBlocks = stat.getAvailableBlocksLong();
            return availableBlocks * blockSize;
        } else {
            return -1;
        }
    }

    /**
     * 判断内部存储空间是否足够
     *
     * @param requiredBytes 所需空间，单位字节
     * @return 如果可用空间大于或等于所需空间返回 true，否则返回 false
     */
    public static boolean isInternalSpaceEnough(long requiredBytes) {
        return getInternalAvailableSpace() >= requiredBytes;
    }

    /**
     * 判断外部存储空间是否足够
     *
     * @param requiredBytes 所需空间，单位字节
     * @return 如果可用空间大于或等于所需空间返回 true，否则返回 false
     */
    public static boolean isExternalSpaceEnough(long requiredBytes) {
        long available = getExternalAvailableSpace();
        return available >= 0 && available >= requiredBytes;
    }

    /**
     * 判断内部存储空间是否小于指定阈值
     *
     * @param thresholdBytes 阈值字节数
     * @return 如果可用空间小于阈值返回 true，否则返回 false
     */
    public static boolean isInternalSpaceLow(long thresholdBytes) {
        return getInternalAvailableSpace() < thresholdBytes;
    }

    /**
     * 判断外部存储空间是否小于指定阈值
     *
     * @param thresholdBytes 阈值字节数
     * @return 如果可用空间小于阈值返回 true，否则返回 false
     */
    public static boolean isExternalSpaceLow(long thresholdBytes) {
        long available = getExternalAvailableSpace();
        return available >= 0 && available < thresholdBytes;
    }

    /**
     * 获取内部存储已用空间，单位字节
     */
    public static long getInternalUsedSpace() {
        return getInternalTotalSpace() - getInternalAvailableSpace();
    }

    /**
     * 获取外部存储已用空间，单位字节
     * 若外部存储不可用，返回 -1
     */
    public static long getExternalUsedSpace() {
        long total = getExternalTotalSpace();
        long available = getExternalAvailableSpace();
        if (total >= 0 && available >= 0) {
            return total - available;
        }
        return -1;
    }

    /**
     * 获取内部存储已用占比（浮点，0~100）
     *
     * @return 已用占比；总量为 0 时返回 0
     */
    public static float getInternalUsagePercentage() {
        long total = getInternalTotalSpace();
        if (total <= 0L) {
            return 0f;
        }
        return (float) (getInternalUsedSpace() * 100.0 / total);
    }

    /**
     * 获取外部存储已用占比（浮点，0~100）
     *
     * @return 已用占比；不可用或总量为 0 时返回 -1
     */
    public static float getExternalUsagePercentage() {
        long total = getExternalTotalSpace();
        long used = getExternalUsedSpace();
        if (total <= 0L || used < 0L) {
            return -1f;
        }
        return (float) (used * 100.0 / total);
    }

    /**
     * 获取内部存储信息（格式化）
     *
     * @return String数组：[总空间, 已用空间, 可用空间]
     * @deprecated 请使用 {@link #getDeviceStorageSpaces()} 或对应原始字节 API
     */
    @Deprecated
    public static String[] getInternalStorageInfo() {
        Context context = DeviceContext.getApplication();
        long total = getInternalTotalSpace();
        long used = getInternalUsedSpace();
        long free = getInternalAvailableSpace();
        return new String[]{
                Formatter.formatFileSize(context, total),
                Formatter.formatFileSize(context, used),
                Formatter.formatFileSize(context, free)
        };
    }

    /**
     * 获取外部存储信息（格式化）
     *
     * @return String数组：[总空间, 已用空间, 可用空间]，不可用返回 ["-","-","-"]
     * @deprecated 请使用 {@link #getDeviceStorageSpaces()} 或对应原始字节 API
     */
    @Deprecated
    public static String[] getExternalStorageInfo() {
        Context context = DeviceContext.getApplication();
        long total = getExternalTotalSpace();
        long used = getExternalUsedSpace();
        long free = getExternalAvailableSpace();
        if (total < 0 || used < 0 || free < 0) {
            return new String[]{"-", "-", "-"};
        }
        return new String[]{
                Formatter.formatFileSize(context, total),
                Formatter.formatFileSize(context, used),
                Formatter.formatFileSize(context, free)
        };
    }

    /**
     * 将字节转换为更易读的单位
     *
     * @param bytes 字节数
     * @return 转换后的字符串，例如 "1.23 GB"
     */
    public static String formatSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format(Locale.getDefault(), "%.2f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
}