package com.xinyi.device.net;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.xinyi.device.DeviceContext;

/**
 * 网络状态监视器
 *
 * <p> 用于监听网络连通性变化。Android 5.0 以下请改用广播方案。 </p>
 *
 * @author 新一
 * @date 2023/11/3 13:55
 */
@RequiresApi(Build.VERSION_CODES.LOLLIPOP)
public class NetworkStatusMonitor {

    /**
     * 网络回调实例
     */
    private final NetworkCallbackImpl mNetworkCallback;

    /**
     * 是否已注册
     */
    private boolean mRegistered;

    /**
     * @param listener 网络状态回调
     */
    public NetworkStatusMonitor(@NonNull final NetworkStatusListener listener) {
        this.mNetworkCallback = new NetworkCallbackImpl(listener);
    }

    /**
     * 注册网络回调监听器
     *
     * <p> 重复调用是安全的。 </p>
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    public void register() {
        if (mRegistered) {
            return;
        }
        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        DeviceContext.getConnectivityManager().registerNetworkCallback(request, mNetworkCallback);
        mRegistered = true;
    }

    /**
     * 取消注册网络回调监听器
     *
     * <p> 重复调用是安全的。 </p>
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    public void unregister() {
        if (!mRegistered) {
            return;
        }
        DeviceContext.getConnectivityManager().unregisterNetworkCallback(mNetworkCallback);
        mRegistered = false;
    }

    /**
     * 是否已注册
     *
     * @return true 表示已注册
     */
    public boolean isRegistered() {
        return mRegistered;
    }

    /**
     * 网络状态回调实现类
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private static class NetworkCallbackImpl extends ConnectivityManager.NetworkCallback {

        /**
         * 网络状态回调监听器
         */
        private final NetworkStatusListener mListener;

        /**
         * 构造函数
         *
         * @param listener 网络状态回调监听器
         */
        public NetworkCallbackImpl(@NonNull NetworkStatusListener listener) {
            this.mListener = listener;
        }

        /**
         * 网络可用回调
         *
         * @param network 网络
         */
        @Override
        public void onAvailable(@NonNull Network network) {
            super.onAvailable(network);
            mListener.onNetworkConnected(network);
        }

        /**
         * 网络丢失回调
         *
         * @param network 网络
         */
        @Override
        public void onLost(@NonNull Network network) {
            super.onLost(network);
            mListener.onNetworkDisconnected(network);
        }
    }
}