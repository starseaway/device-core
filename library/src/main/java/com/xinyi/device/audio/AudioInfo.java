package com.xinyi.device.audio;

import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;

import com.xinyi.device.DeviceContext;

/**
 * 音频信息查询
 *
 * @author 新一
 * @date 2026/7/31 16:10
 */
public final class AudioInfo {

    private AudioInfo() { }

    /**
     * 读取当前音频快照
     */
    public static AudioSnapshot getAudioSnapshot() {
        AudioManager audioManager = DeviceContext.getAudioManager();
        if (audioManager == null) {
            return new AudioSnapshot(0, 0, 0,
                    0, false, false, false);
        }

        int mediaVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        int mediaMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int ringVolume = audioManager.getStreamVolume(AudioManager.STREAM_RING);
        int ringMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING);
        boolean musicActive = audioManager.isMusicActive();
        boolean wiredHeadset = isWiredHeadsetConnected(audioManager);
        boolean bluetoothA2dp = isBluetoothA2dpConnected(audioManager);

        return new AudioSnapshot(
                mediaVolume,
                mediaMax,
                ringVolume,
                ringMax,
                musicActive,
                wiredHeadset,
                bluetoothA2dp
        );
    }

    /**
     * 媒体音量当前值
     */
    public static int getMediaVolume() {
        return getAudioSnapshot().getMediaVolume();
    }

    /**
     * 是否接入有线耳机
     */
    public static boolean isWiredHeadsetOn() {
        return getAudioSnapshot().isWiredHeadsetOn();
    }

    /**
     * 是否连接蓝牙媒体音频
     */
    public static boolean isBluetoothA2dpOn() {
        return getAudioSnapshot().isBluetoothA2dpOn();
    }

    /**
     * 判断是否接入有线耳机
     *
     * @param audioManager 音频管理器
     */
    private static boolean isWiredHeadsetConnected(AudioManager audioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioDeviceInfo[] devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (devices == null) {
                return false;
            }
            for (AudioDeviceInfo device : devices) {
                int type = device.getType();
                if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET) {
                    return true;
                }
            }
            return false;
        }
        // noinspection deprecation
        return audioManager.isWiredHeadsetOn();
    }

    /**
     * 判断是否连接蓝牙 A2DP 音频设备
     *
     * @param audioManager 音频管理器
     */
    private static boolean isBluetoothA2dpConnected(AudioManager audioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioDeviceInfo[] devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (devices == null) {
                return false;
            }
            for (AudioDeviceInfo device : devices) {
                if (device.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) {
                    return true;
                }
            }
            return false;
        }
        // noinspection deprecation
        return audioManager.isBluetoothA2dpOn();
    }
}