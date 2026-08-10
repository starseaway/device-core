package com.xinyi.device.bluetooth;

import android.bluetooth.BluetoothAdapter;
import android.os.Build;

import com.xinyi.device.DeviceContext;
import com.xinyi.device.utils.SettingsNavigator;

/**
 * 蓝牙控制
 *
 * <p> 负责开关适配器与跳转系统蓝牙设置；状态读取请使用 {@link BluetoothInfo}。 </p>
 *
 * <p> Android 13+ 普通应用通常无法静默开关蓝牙，失败时请引导用户打开系统设置。 </p>
 *
 * @author 新一
 * @date 2026/8/10 11:20
 */
public final class BluetoothController {

    private BluetoothController() { }

    /**
     * 尝试开启蓝牙适配器
     *
     * @return true 表示系统已接受开启请求；不支持、无权限或系统拒绝时返回 false
     */
    @SuppressWarnings("deprecation")
    public static boolean enable() {
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return false;
        }
        if (!BluetoothInfo.hasConnectPermission()) {
            return false;
        }
        try {
            if (adapter.isEnabled()) {
                return true;
            }
            return adapter.enable();
        } catch (SecurityException ignored) {
            return false;
        }
    }

    /**
     * 尝试关闭蓝牙适配器
     *
     * @return true 表示系统已接受关闭请求；不支持、无权限或系统拒绝时返回 false
     */
    @SuppressWarnings("deprecation")
    public static boolean disable() {
        BluetoothAdapter adapter = DeviceContext.getBluetoothAdapter();
        if (adapter == null) {
            return false;
        }
        if (!BluetoothInfo.hasConnectPermission()) {
            return false;
        }
        try {
            if (!adapter.isEnabled()) {
                return true;
            }
            return adapter.disable();
        } catch (SecurityException ignored) {
            return false;
        }
    }

    /**
     * 打开系统蓝牙设置页
     *
     * <p> 高版本无法静默开关时，优先引导用户到此页面。 </p>
     */
    public static void openBluetoothSettings() {
        SettingsNavigator.openBluetoothSettings();
    }

    /**
     * 开启蓝牙；失败则打开系统蓝牙设置
     *
     * @return true 表示已开启或开启请求已发出；false 表示已改为打开设置页或完全失败
     */
    public static boolean enableOrOpenSettings() {
        if (BluetoothInfo.isEnabled()) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            openBluetoothSettings();
            return false;
        }
        if (enable()) {
            return true;
        }
        openBluetoothSettings();
        return false;
    }
}