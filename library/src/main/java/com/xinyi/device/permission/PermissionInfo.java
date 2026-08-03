package com.xinyi.device.permission;

import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.xinyi.device.DeviceContext;

/**
 * 权限状态查询
 *
 * @author 新一
 * @date 2026/7/31 16:50
 */
public final class PermissionInfo {

    private PermissionInfo() { }

    /**
     * 判断指定权限是否已授予
     *
     * @param permission 权限名，例如 {@link android.Manifest.permission#CAMERA}
     * @return true 表示已授予
     */
    public static boolean isGranted(@NonNull String permission) {
        return check(permission) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 判断一组权限是否全部已授予
     *
     * @param permissions 权限列表
     */
    public static boolean isAllGranted(@NonNull String... permissions) {
        for (String permission : permissions) {
            if (!isGranted(permission)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断一组权限是否至少有一项已授予
     *
     * @param permissions 权限列表
     * @return true 表示至少一项已授予
     */
    public static boolean isAnyGranted(@NonNull String... permissions) {
        for (String permission : permissions) {
            if (isGranted(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查权限状态
     *
     * @param permission 权限名
     * @return {@link PackageManager#PERMISSION_GRANTED} 或 {@link PackageManager#PERMISSION_DENIED}
     */
    public static int check(@NonNull String permission) {
        return ContextCompat.checkSelfPermission(DeviceContext.getApplication(), permission);
    }

    /**
     * 应用通知是否对用户可见（系统通知开关）
     *
     * @return true 表示通知未被系统关闭；Android 7.0 以下默认视为开启
     */
    public static boolean areNotificationsEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            NotificationManager manager = DeviceContext.getSystemService(Context.NOTIFICATION_SERVICE);
            return manager != null && manager.areNotificationsEnabled();
        }
        return true;
    }
}