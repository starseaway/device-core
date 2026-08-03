package com.xinyi.device.info;

import android.os.Build;
import android.util.Log;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;

/**
 * CPU 与系统负载信息
 *
 * <p> 提供 CPU 架构、频率、使用率及系统负载等一次性查询能力。 </p>
 *
 * @author 新一
 * @date 2026/7/31 09:50
 */
public final class CpuInfo {

    /**
     * 日志标签
     */
    private static final String TAG = "CpuInfo";

    /**
     * 上一次采样的 idle 时间
     */
    private static volatile long sLastIdle = -1L;

    /**
     * 上一次采样的 total 时间
     */
    private static volatile long sLastTotal = -1L;

    /**
     * 工具类，禁止实例化
     */
    private CpuInfo() {
    }

    /**
     * 获取 CPU 使用率（0~100）
     *
     * <p>
     *   基于相邻两次 {@code /proc/stat} 采样的差值计算。
     *   首次调用会进行短间隔二次采样；之后可直接返回相对上一拍的占用率。
     * </p>
     *
     * @return CPU 使用率；读取失败返回 -1
     */
    public static float getCpuUsage() {
        long[] first = readCpuTimes();
        if (first == null) {
            return -1f;
        }
        if (sLastTotal <= 0L) {
            try {
                Thread.sleep(200L);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            long[] second = readCpuTimes();
            if (second == null) {
                return -1f;
            }
            sLastIdle = first[0];
            sLastTotal = first[1];
            return computeUsage(first, second);
        }
        float usage = computeUsage(new long[]{sLastIdle, sLastTotal}, first);
        sLastIdle = first[0];
        sLastTotal = first[1];
        return usage;
    }

    /**
     * 获取 CPU 核心数
     *
     * @return 核心数
     */
    public static int getCpuCoreCount() {
        return Runtime.getRuntime().availableProcessors();
    }

    /**
     * 获取主 ABI
     *
     * @return ABI 名称；不可用时返回空字符串
     */
    public static String getCpuAbi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            String[] abis = Build.SUPPORTED_ABIS;
            return abis != null && abis.length > 0 && abis[0] != null ? abis[0] : "";
        }
        // noinspection deprecation
        return Build.CPU_ABI != null ? Build.CPU_ABI : "";
    }

    /**
     * 获取 CPU 型号描述
     *
     * @return 型号描述；读取失败返回空字符串
     */
    public static String getCpuModel() {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"/system/bin/cat", "/proc/cpuinfo"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder cpuInfo = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (cpuInfo.length() > 0) {
                    cpuInfo.append(' ');
                }
                cpuInfo.append(line);
            }
            reader.close();
            return cpuInfo.toString().trim();
        } catch (IOException exception) {
            Log.e(TAG, "读取 CPU 型号失败", exception);
            return "";
        }
    }

    /**
     * 获取 CPU 最大频率（kHz）
     *
     * @return 频率；失败返回 -1
     */
    public static long getCpuMaxFrequency() {
        return readCpuFreq("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq");
    }

    /**
     * 获取 CPU 最小频率（kHz）
     *
     * @return 频率；失败返回 -1
     */
    public static long getCpuMinFrequency() {
        return readCpuFreq("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_min_freq");
    }

    /**
     * 获取 CPU 当前频率（kHz）
     *
     * @return 频率；失败返回 -1
     */
    public static long getCpuCurrentFrequency() {
        return readCpuFreq("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq");
    }

    /**
     * 获取系统负载（1 / 5 / 15 分钟）
     *
     * @return 长度为 3 的数组；读取失败时对应项为 0
     */
    public static float[] getSystemLoadAverage() {
        float[] load = new float[3];
        try (RandomAccessFile reader = new RandomAccessFile("/proc/loadavg", "r")) {
            String line = reader.readLine();
            if (line != null) {
                String[] parts = line.split(" ");
                if (parts.length >= 3) {
                    load[0] = Float.parseFloat(parts[0]);
                    load[1] = Float.parseFloat(parts[1]);
                    load[2] = Float.parseFloat(parts[2]);
                }
            }
        } catch (IOException exception) {
            Log.e(TAG, "读取系统负载失败", exception);
        }
        return load;
    }

    /**
     * 根据前后两次 [idle, total] 采样计算 CPU 使用率
     *
     * @param previous 上一次采样值
     * @param current  本次采样值
     * @return 使用率（0~100）
     */
    private static float computeUsage(long[] previous, long[] current) {
        long idleDelta = current[0] - previous[0];
        long totalDelta = current[1] - previous[1];
        if (totalDelta <= 0L) {
            return 0f;
        }
        float usage = (totalDelta - idleDelta) * 100f / totalDelta;
        if (usage < 0f) {
            return 0f;
        }
        return Math.min(usage, 100f);
    }

    /**
     * 读取 {@code /proc/stat} 汇总的 CPU 时间片
     *
     * @return [idle, total]；失败返回 null
     */
    private static long[] readCpuTimes() {
        try (RandomAccessFile reader = new RandomAccessFile("/proc/stat", "r")) {
            String line = reader.readLine();
            if (line == null) {
                return null;
            }
            String[] cpuStats = line.trim().split("\\s+");
            if (cpuStats.length < 5) {
                return null;
            }
            long idleTime = Long.parseLong(cpuStats[4]);
            long totalTime = 0L;
            for (int i = 1; i < cpuStats.length; i++) {
                totalTime += Long.parseLong(cpuStats[i]);
            }
            return new long[]{idleTime, totalTime};
        } catch (Exception exception) {
            Log.e(TAG, "读取 CPU 统计失败", exception);
            return null;
        }
    }

    /**
     * 读取指定 cpufreq 节点的频率值
     *
     * @param path sysfs 节点路径
     * @return 频率（kHz）；失败返回 -1
     */
    private static long readCpuFreq(String path) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(path)))) {
            String line = reader.readLine();
            if (line != null) {
                return Long.parseLong(line.trim());
            }
        } catch (Exception exception) {
            Log.e(TAG, "读取 CPU 频率失败", exception);
        }
        return -1L;
    }
}
