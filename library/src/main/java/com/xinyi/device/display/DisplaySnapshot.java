package com.xinyi.device.display;

/**
 * 显示相关快照
 *
 * @author 新一
 * @date 2026/7/31 15:37
 */
public final class DisplaySnapshot {

    /**
     * 刷新率（Hz）
     */
    private final float refreshRateHz;

    /**
     * 系统亮度（0~255）；不可用为 -1
     */
    private final int brightness;

    /**
     * 是否具备 HDR 能力
     */
    private final boolean hdrCapable;

    /**
     * 宽度像素
     */
    private final int widthPixels;

    /**
     * 高度像素
     */
    private final int heightPixels;

    /**
     * 构造函数
     */
    public DisplaySnapshot(
            float refreshRateHz,
            int brightness,
            boolean hdrCapable,
            int widthPixels,
            int heightPixels
    ) {
        this.refreshRateHz = refreshRateHz;
        this.brightness = brightness;
        this.hdrCapable = hdrCapable;
        this.widthPixels = widthPixels;
        this.heightPixels = heightPixels;
    }

    public float getRefreshRateHz() {
        return refreshRateHz;
    }

    public int getBrightness() {
        return brightness;
    }

    public boolean isHdrCapable() {
        return hdrCapable;
    }

    public int getWidthPixels() {
        return widthPixels;
    }

    public int getHeightPixels() {
        return heightPixels;
    }
}
