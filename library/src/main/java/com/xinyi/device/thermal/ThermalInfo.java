package com.xinyi.device.thermal;

import android.os.Build;
import android.os.PowerManager;

import androidx.annotation.RequiresApi;

import com.xinyi.device.DeviceContext;

/**
 * 设备热状态查询
 *
 * @author 新一
 * @date 2026/7/31 13:26
 */
public final class ThermalInfo {

    private ThermalInfo() { }

    /**
     * 读取当前热状态快照
     *
     * @return 热状态快照
     */
    public static ThermalSnapshot getThermalSnapshot() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return new ThermalSnapshot(ThermalStatus.UNSUPPORTED, false);
        }
        return readSupported();
    }

    /**
     * 当前热状态
     *
     * @return 热状态；不支持时为 {@link ThermalStatus#UNSUPPORTED}
     */
    public static ThermalStatus getThermalStatus() {
        return getThermalSnapshot().getStatus();
    }

    /**
     * 当前设备是否支持热状态 API
     */
    public static boolean isThermalApiSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    /**
     * 通过 {@link PowerManager} 读取当前热状态（Android 10 及以上）
     *
     * @return 热状态快照
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private static ThermalSnapshot readSupported() {
        PowerManager powerManager = DeviceContext.getPowerManager();
        if (powerManager == null) {
            return new ThermalSnapshot(ThermalStatus.UNSUPPORTED, false);
        }
        int status = powerManager.getCurrentThermalStatus();
        return new ThermalSnapshot(ThermalStatus.fromPowerManager(status), true);
    }
}