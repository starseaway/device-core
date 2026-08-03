package com.xinyi.device.net;

import android.net.Network;

import androidx.annotation.NonNull;

/**
 * 网络状态监听回调
 *
 * @author 新一
 * @date 2026/7/31 11:10
 */
public interface NetworkStatusListener {

    /**
     * 网络已连接
     *
     * @param network 可用网络
     */
    void onNetworkConnected(@NonNull Network network);

    /**
     * 网络已断开
     *
     * @param network 已断开的网络
     */
    void onNetworkDisconnected(@NonNull Network network);
}
