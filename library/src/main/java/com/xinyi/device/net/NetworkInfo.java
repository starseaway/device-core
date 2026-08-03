package com.xinyi.device.net;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

import androidx.annotation.RequiresApi;

import com.xinyi.device.DeviceContext;

/**
 * 网络详情查询
 *
 * @author 新一
 * @date 2026/7/31 11:42
 */
public final class NetworkInfo {

    private NetworkInfo() { }

    /**
     * 读取当前网络快照
     */
    public static NetworkSnapshot getNetworkSnapshot() {
        ConnectivityManager connectivityManager = DeviceContext.getConnectivityManager();
        if (connectivityManager == null) {
            return disconnectedSnapshot();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return readModern(connectivityManager);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return readLollipop(connectivityManager);
        }
        return readLegacy(connectivityManager);
    }

    /**
     * 当前是否具备可用网络
     */
    public static boolean isConnected() {
        return getNetworkSnapshot().isConnected();
    }

    /**
     * 当前是否为计费网络
     */
    public static boolean isMetered() {
        return getNetworkSnapshot().isMetered();
    }

    /**
     * 当前网络类型
     */
    public static NetworkType getNetworkType() {
        return getNetworkSnapshot().getType();
    }

    /**
     * 基于活跃网络读取快照
     *
     * @param connectivityManager 连接管理器
     */
    @RequiresApi(Build.VERSION_CODES.M)
    private static NetworkSnapshot readModern(ConnectivityManager connectivityManager) {
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return disconnectedSnapshot();
        }
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        if (capabilities == null) {
            return disconnectedSnapshot();
        }
        return fromCapabilities(connectivityManager, capabilities);
    }

    /**
     * 遍历全部网络查找可用的互联网连接
     *
     * @param connectivityManager 连接管理器
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    @SuppressWarnings("deprecation")
    private static NetworkSnapshot readLollipop(ConnectivityManager connectivityManager) {
        Network[] networks = connectivityManager.getAllNetworks();
        for (Network network : networks) {
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return fromCapabilities(connectivityManager, capabilities);
            }
        }
        return disconnectedSnapshot();
    }

    /**
     * Android 5.0 以下：基于已废弃 API 读取活跃网络
     *
     * @param connectivityManager 连接管理器
     */
    @SuppressWarnings("deprecation")
    private static NetworkSnapshot readLegacy(ConnectivityManager connectivityManager) {
        android.net.NetworkInfo active = connectivityManager.getActiveNetworkInfo();
        if (active == null || !active.isConnected()) {
            return disconnectedSnapshot();
        }
        NetworkType type = mapLegacyType(active.getType());
        boolean metered = connectivityManager.isActiveNetworkMetered();
        int wifiRssi = type == NetworkType.WIFI ? readWifiRssi() : Integer.MIN_VALUE;
        return new NetworkSnapshot(
                true,
                type,
                metered,
                true,
                false,
                wifiRssi,
                -1,
                -1
        );
    }

    /**
     * 根据网络能力集合组装快照
     *
     * @param connectivityManager 连接管理器
     * @param capabilities        网络能力
     * @return 网络快照
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private static NetworkSnapshot fromCapabilities(
            ConnectivityManager connectivityManager,
            NetworkCapabilities capabilities
    ) {
        boolean connected = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean validated = Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        boolean vpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
        NetworkType type = mapTransport(capabilities);
        boolean metered = connectivityManager.isActiveNetworkMetered();
        int wifiRssi = type == NetworkType.WIFI ? readWifiRssi() : Integer.MIN_VALUE;

        int downstream = -1;
        int upstream = -1;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int down = capabilities.getLinkDownstreamBandwidthKbps();
            int up = capabilities.getLinkUpstreamBandwidthKbps();
            downstream = down > 0 ? down : -1;
            upstream = up > 0 ? up : -1;
        }

        return new NetworkSnapshot(
                connected,
                type,
                metered,
                validated,
                vpn,
                wifiRssi,
                downstream,
                upstream
        );
    }

    /**
     * 将网络能力的传输层类型映射为 {@link NetworkType}
     *
     * @param capabilities 网络能力
     * @return 网络类型
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private static NetworkType mapTransport(NetworkCapabilities capabilities) {
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return NetworkType.WIFI;
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            return NetworkType.CELLULAR;
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            return NetworkType.ETHERNET;
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) {
            return NetworkType.BLUETOOTH;
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
            return NetworkType.VPN;
        }
        return NetworkType.OTHER;
    }

    /**
     * 将已废弃的 {@link ConnectivityManager} 网络类型映射为 {@link NetworkType}
     *
     * @param type 旧版网络类型常量
     * @return 网络类型
     */
    @SuppressWarnings("deprecation")
    private static NetworkType mapLegacyType(int type) {
        switch (type) {
            case ConnectivityManager.TYPE_WIFI:
                return NetworkType.WIFI;
            case ConnectivityManager.TYPE_MOBILE:
            case ConnectivityManager.TYPE_MOBILE_DUN:
            case ConnectivityManager.TYPE_MOBILE_HIPRI:
            case ConnectivityManager.TYPE_MOBILE_MMS:
            case ConnectivityManager.TYPE_MOBILE_SUPL:
                return NetworkType.CELLULAR;
            case ConnectivityManager.TYPE_ETHERNET:
                return NetworkType.ETHERNET;
            case ConnectivityManager.TYPE_BLUETOOTH:
                return NetworkType.BLUETOOTH;
            case ConnectivityManager.TYPE_VPN:
                return NetworkType.VPN;
            default:
                return NetworkType.OTHER;
        }
    }

    /**
     * 读取当前 Wi-Fi 信号强度
     *
     * @return RSSI（dBm）；未连接或不可用时返回 {@link Integer#MIN_VALUE}
     */
    @SuppressWarnings("deprecation")
    private static int readWifiRssi() {
        try {
            WifiManager wifiManager = DeviceContext.getWifiManager();
            if (wifiManager == null) {
                return Integer.MIN_VALUE;
            }
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            if (wifiInfo == null) {
                return Integer.MIN_VALUE;
            }
            int rssi = wifiInfo.getRssi();
            // WifiInfo 内部 INVALID_RSSI = -127：未连接/无有效测量时的哨兵值，不是真实信号
            if (rssi <= -127) {
                return Integer.MIN_VALUE;
            }
            return rssi;
        } catch (Exception ignored) {
            return Integer.MIN_VALUE;
        }
    }

    /**
     * 构造无网络时的默认快照
     *
     * @return 已断开状态的网络快照
     */
    private static NetworkSnapshot disconnectedSnapshot() {
        return new NetworkSnapshot(
                false,
                NetworkType.NONE,
                false,
                false,
                false,
                Integer.MIN_VALUE,
                -1,
                -1
        );
    }
}