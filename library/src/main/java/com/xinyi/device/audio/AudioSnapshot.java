package com.xinyi.device.audio;

/**
 * 音频状态快照
 *
 * @author 新一
 * @date 2026/7/31 16:19
 */
public final class AudioSnapshot {

    /**
     * 媒体音量
     */
    private final int mediaVolume;

    /**
     * 媒体最大音量
     */
    private final int mediaMaxVolume;

    /**
     * 铃声音量
     */
    private final int ringVolume;

    /**
     * 铃声最大音量
     */
    private final int ringMaxVolume;

    /**
     * 是否有音乐在播放
     */
    private final boolean musicActive;

    /**
     * 是否接入有线耳机
     */
    private final boolean wiredHeadsetOn;

    /**
     * 是否连接蓝牙 A2DP
     */
    private final boolean bluetoothA2dpOn;

    /**
     * 构造函数
     */
    public AudioSnapshot(
            int mediaVolume,
            int mediaMaxVolume,
            int ringVolume,
            int ringMaxVolume,
            boolean musicActive,
            boolean wiredHeadsetOn,
            boolean bluetoothA2dpOn
    ) {
        this.mediaVolume = mediaVolume;
        this.mediaMaxVolume = mediaMaxVolume;
        this.ringVolume = ringVolume;
        this.ringMaxVolume = ringMaxVolume;
        this.musicActive = musicActive;
        this.wiredHeadsetOn = wiredHeadsetOn;
        this.bluetoothA2dpOn = bluetoothA2dpOn;
    }

    public int getMediaVolume() {
        return mediaVolume;
    }

    public int getMediaMaxVolume() {
        return mediaMaxVolume;
    }

    public int getRingVolume() {
        return ringVolume;
    }

    public int getRingMaxVolume() {
        return ringMaxVolume;
    }

    public boolean isMusicActive() {
        return musicActive;
    }

    public boolean isWiredHeadsetOn() {
        return wiredHeadsetOn;
    }

    public boolean isBluetoothA2dpOn() {
        return bluetoothA2dpOn;
    }

    /**
     * 媒体音量占比（0~100）
     */
    public int getMediaVolumePercent() {
        if (mediaMaxVolume <= 0) {
            return 0;
        }
        return Math.min(100, Math.max(0, (int) ((mediaVolume * 100.0) / mediaMaxVolume)));
    }
}