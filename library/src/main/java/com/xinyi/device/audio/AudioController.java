package com.xinyi.device.audio;

import android.media.AudioManager;
import android.os.Build;

import com.xinyi.device.DeviceContext;

/**
 * 音频调节控制
 *
 * @author 新一
 * @date 2026/8/3 17:30
 */
public final class AudioController {

    private AudioController() { }

    /**
     * 设置媒体音量
     *
     * <p> 超出 [0, max] 的值会被钳制 </p>
     *
     * @param volume 目标音量
     * @param showUi 是否显示系统音量条
     */
    public static boolean setMediaVolume(int volume, boolean showUi) {
        return setStreamVolume(AudioManager.STREAM_MUSIC, volume, showUi);
    }

    /**
     * 设置铃声音量
     *
     * <p> 超出 [0, max] 的值会被钳制 </p>
     *
     * @param volume 目标音量
     * @param showUi 是否显示系统音量条
     */
    public static boolean setRingVolume(int volume, boolean showUi) {
        return setStreamVolume(AudioManager.STREAM_RING, volume, showUi);
    }

    /**
     * 按媒体音量最大档位比例设置（0~100）
     *
     * @param percent 百分比
     * @param showUi  是否显示系统音量条
     */
    public static boolean setMediaVolumePercent(int percent, boolean showUi) {
        AudioManager audioManager = DeviceContext.getAudioManager();
        if (audioManager == null) {
            return false;
        }
        int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int clampedPercent = Math.min(100, Math.max(0, percent));
        int volume = max <= 0 ? 0 : Math.round(max * (clampedPercent / 100f));
        return setStreamVolume(AudioManager.STREAM_MUSIC, volume, showUi);
    }

    /**
     * 调高媒体音量一档
     *
     * @param showUi 是否显示系统音量条
     */
    public static boolean raiseMediaVolume(boolean showUi) {
        return adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, showUi);
    }

    /**
     * 调低媒体音量一档
     *
     * @param showUi 是否显示系统音量条
     */
    public static boolean lowerMediaVolume(boolean showUi) {
        return adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, showUi);
    }

    /**
     * 静音媒体流
     *
     * @param showUi 是否显示系统音量条（仅 API 23+ 生效）
     */
    public static boolean muteMedia(boolean showUi) {
        return setMediaMute(true, showUi);
    }

    /**
     * 取消媒体流静音
     *
     * @param showUi 是否显示系统音量条（仅 API 23+ 生效）
     */
    public static boolean unmuteMedia(boolean showUi) {
        return setMediaMute(false, showUi);
    }

    /**
     * 设置媒体流静音状态
     *
     * @param mute true 静音；false 取消静音
     * @param showUi 是否显示系统音量条（仅 API 23+ 生效）
     * @return true 表示设置成功；AudioManager 不可用时返回 false
     */
    @SuppressWarnings("deprecation")
    private static boolean setMediaMute(boolean mute, boolean showUi) {
        AudioManager audioManager = DeviceContext.getAudioManager();
        if (audioManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int direction = mute ? AudioManager.ADJUST_MUTE : AudioManager.ADJUST_UNMUTE;
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, toFlags(showUi));
        } else {
            audioManager.setStreamMute(AudioManager.STREAM_MUSIC, mute);
        }
        return true;
    }

    /**
     * 设置指定音频流音量
     *
     * @param streamType 音频流类型（如 {@link AudioManager#STREAM_MUSIC}）
     * @param volume 目标音量
     * @param showUi 是否显示系统音量条
     * @return true 表示设置成功；AudioManager 不可用时返回 false
     */
    public static boolean setStreamVolume(int streamType, int volume, boolean showUi) {
        AudioManager audioManager = DeviceContext.getAudioManager();
        if (audioManager == null) {
            return false;
        }
        int max = audioManager.getStreamMaxVolume(streamType);
        int clamped = Math.min(max, Math.max(0, volume));
        audioManager.setStreamVolume(streamType, clamped, toFlags(showUi));
        return true;
    }

    /**
     * 调节指定音频流音量
     *
     * @param streamType 音频流类型
     * @param direction 调节方向（如 {@link AudioManager#ADJUST_RAISE}）
     * @param showUi 是否显示系统音量条
     * @return true 表示调节成功；AudioManager 不可用时返回 false
     */
    public static boolean adjustStreamVolume(int streamType, int direction, boolean showUi) {
        AudioManager audioManager = DeviceContext.getAudioManager();
        if (audioManager == null) {
            return false;
        }
        audioManager.adjustStreamVolume(streamType, direction, toFlags(showUi));
        return true;
    }

    /**
     * 将是否显示 UI 转为 AudioManager flags
     *
     * @param showUi 是否显示系统音量条
     */
    private static int toFlags(boolean showUi) {
        return showUi ? AudioManager.FLAG_SHOW_UI : 0;
    }
}