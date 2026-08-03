package com.xinyi.device.app;

import android.app.ActivityManager;
import android.app.Application;
import android.os.Process;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.xinyi.device.DeviceContext;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;

/**
 * 应用进程状态查询
 *
 * <p> 查询本应用或可见范围内的进程/服务存活情况。</p>
 *
 * <p> 注意：高版本系统对跨应用进程可见性有限制，跨包结果仅作尽力而为。</p>
 *
 * @author 新一
 * @date 2026/7/31 17:50
 */
public final class AppProcessInfo {

    /**
     * 工具类，禁止实例化
     */
    private AppProcessInfo() { }

    /**
     * 当前进程是否为主进程
     */
    public static boolean isMainProcess() {
        String processName = getCurrentProcessName();
        String packageName = DeviceContext.getPackageName();
        return processName != null && processName.equals(packageName);
    }

    /**
     * 获取当前进程名
     *
     * @return 进程名；失败时返回空字符串
     */
    public static String getCurrentProcessName() {
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            String name = Application.getProcessName();
            return name != null ? name : "";
        }
        String fromProc = readProcessNameFromProc();
        if (fromProc != null && !fromProc.isEmpty()) {
            return fromProc;
        }
        return findProcessNameByPid(Process.myPid());
    }

    /**
     * 指定包名是否存在运行中的进程
     *
     * @param packageName 包名
     */
    public static boolean isAppProcessRunning(@NonNull String packageName) {
        ActivityManager activityManager = DeviceContext.getActivityManager();
        if (activityManager == null) {
            return false;
        }
        List<ActivityManager.RunningAppProcessInfo> processes = activityManager.getRunningAppProcesses();
        if (processes == null) {
            return false;
        }
        for (ActivityManager.RunningAppProcessInfo processInfo : processes) {
            if (processInfo == null) {
                continue;
            }
            if (packageName.equals(processInfo.processName)) {
                return true;
            }
            if (processInfo.pkgList != null) {
                for (String pkg : processInfo.pkgList) {
                    if (packageName.equals(pkg)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 当前应用是否存在运行中的进程
     *
     * @return true 表示正在运行
     */
    public static boolean isAppProcessRunning() {
        return isAppProcessRunning(DeviceContext.getPackageName());
    }

    /**
     * 指定服务类是否在运行（尽力查询）
     *
     * @param serviceClass 服务 Class
     */
    public static boolean isServiceRunning(@NonNull Class<?> serviceClass) {
        return isServiceRunning(serviceClass.getName());
    }

    /**
     * 指定服务类名是否在运行（尽力查询）
     *
     * @param serviceClassName 服务全类名
     */
    @SuppressWarnings("deprecation")
    public static boolean isServiceRunning(@NonNull String serviceClassName) {
        ActivityManager activityManager = DeviceContext.getActivityManager();
        if (activityManager == null) {
            return false;
        }
        List<ActivityManager.RunningServiceInfo> services =
                activityManager.getRunningServices(Integer.MAX_VALUE);
        if (services == null) {
            return false;
        }
        for (ActivityManager.RunningServiceInfo serviceInfo : services) {
            if (serviceInfo != null
                    && serviceInfo.service != null
                    && serviceClassName.equals(serviceInfo.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从 /proc/self/cmdline 读取当前进程名
     *
     * @return 进程名；读取失败时返回 null
     */
    @Nullable
    private static String readProcessNameFromProc() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/cmdline"))) {
            String line = reader.readLine();
            if (line == null) {
                return null;
            }
            int end = line.indexOf(0);
            return end >= 0 ? line.substring(0, end) : line.trim();
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 在可见运行进程列表中按 pid 查找进程名
     *
     * @param pid 进程 id
     * @return 进程名；未找到时返回空字符串
     */
    @NonNull
    private static String findProcessNameByPid(int pid) {
        ActivityManager activityManager = DeviceContext.getActivityManager();
        if (activityManager == null) {
            return "";
        }
        List<ActivityManager.RunningAppProcessInfo> processes = activityManager.getRunningAppProcesses();
        if (processes == null) {
            return "";
        }
        for (ActivityManager.RunningAppProcessInfo processInfo : processes) {
            if (processInfo != null && processInfo.pid == pid && processInfo.processName != null) {
                return processInfo.processName;
            }
        }
        return "";
    }
}