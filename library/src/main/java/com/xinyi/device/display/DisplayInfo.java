package com.xinyi.device.display;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.xinyi.device.DeviceContext;

/**
 * 显示信息查询
 *
 * <p> 提供屏幕刷新率、亮度、HDR 能力等一次性读取 </p>
 *
 * @author 新一
 * @date 2026/7/31 15:50
 */
public final class DisplayInfo {

    /**
     * 工具类，禁止实例化
     */
    private DisplayInfo() {
    }

    /**
     * 读取当前显示快照
     */
    public static DisplaySnapshot getDisplaySnapshot() {
        Display display = resolveDisplay();
        float refreshRate = display != null ? display.getRefreshRate() : 0f;
        int brightness = readBrightness();
        boolean hdrCapable = isHdrCapable(display);
        int[] size = readSizePixels(display);

        return new DisplaySnapshot(
                refreshRate,
                brightness,
                hdrCapable,
                size[0],
                size[1]
        );
    }

    /**
     * 获取屏幕刷新率（Hz）
     *
     * @return 刷新率
     */
    public static float getRefreshRateHz() {
        return getDisplaySnapshot().getRefreshRateHz();
    }

    /**
     * 获取系统亮度（0~255）
     *
     * @return 亮度；不可用为 -1
     */
    public static int getBrightness() {
        return getDisplaySnapshot().getBrightness();
    }

    /**
     * 是否具备 HDR 能力
     *
     * @return true 表示支持 HDR
     */
    public static boolean isHdrCapable() {
        return getDisplaySnapshot().isHdrCapable();
    }

    /**
     * 获取默认显示器
     *
     * @return 默认 {@link Display}；不可用时返回 null
     */
    private static Display resolveDisplay() {
        DisplayManager displayManager = (DisplayManager)
                DeviceContext.getApplication().getSystemService(Context.DISPLAY_SERVICE);
        if (displayManager == null) {
            return null;
        }
        return displayManager.getDisplay(Display.DEFAULT_DISPLAY);
    }

    /**
     * 读取屏幕物理像素尺寸
     *
     * @param display 目标显示器，可为 null
     * @return [widthPixels, heightPixels]
     */
    @SuppressWarnings("deprecation")
    private static int[] readSizePixels(Display display) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowManager windowManager = DeviceContext.getWindowManager();
            if (windowManager != null) {
                Rect bounds = windowManager.getMaximumWindowMetrics().getBounds();
                return new int[]{bounds.width(), bounds.height()};
            }
        }
        if (display != null) {
            DisplayMetrics metrics = new DisplayMetrics();
            display.getRealMetrics(metrics);
            return new int[]{metrics.widthPixels, metrics.heightPixels};
        }
        DisplayMetrics metrics = DeviceContext.getResources().getDisplayMetrics();
        return new int[]{metrics.widthPixels, metrics.heightPixels};
    }

    /**
     * 读取系统亮度设置
     *
     * @return 亮度（0~255）；读取失败返回 -1
     */
    private static int readBrightness() {
        try {
            ContentResolver resolver = DeviceContext.getApplication().getContentResolver();
            return Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS);
        } catch (Settings.SettingNotFoundException ignored) {
            return -1;
        }
    }

    /**
     * 判断显示器是否具备 HDR 能力
     *
     * @param display 目标显示器，可为 null
     * @return true 表示支持 HDR
     */
    @SuppressWarnings("deprecation")
    private static boolean isHdrCapable(Display display) {
        if (display == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            int[] types = display.getMode().getSupportedHdrTypes();
            return types.length > 0;
        }
        Display.HdrCapabilities capabilities = display.getHdrCapabilities();
        if (capabilities == null) {
            return false;
        }
        int[] types = capabilities.getSupportedHdrTypes();
        return types != null && types.length > 0;
    }
}