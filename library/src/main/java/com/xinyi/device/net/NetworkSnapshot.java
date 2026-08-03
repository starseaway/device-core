package com.xinyi.device.net;

/**
 * 网络状态快照
 *
 * @author 新一
 * @date 2026/7/31 11:50
 */
public final class NetworkSnapshot {

    /**
     * 是否具备可用网络
     */
    private final boolean connected;

    /**
     * 网络类型
     */
    private final NetworkType type;

    /**
     * 是否计费网络
     */
    private final boolean metered;

    /**
     * 是否已通过系统连通性校验
     */
    private final boolean validated;

    /**
     * 当前能力中是否包含 VPN 传输
     */
    private final boolean vpn;

    /**
     * Wi-Fi 信号强度（dBm）；不可用为 {@link Integer#MIN_VALUE}
     */
    private final int wifiRssi;

    /**
     * 下行带宽估算（Kbps）；不可用为 -1
     */
    private final int linkDownstreamKbps;

    /**
     * 上行带宽估算（Kbps）；不可用为 -1
     */
    private final int linkUpstreamKbps;

    /**
     * 构造函数
     */
    public NetworkSnapshot(
            boolean connected,
            NetworkType type,
            boolean metered,
            boolean validated,
            boolean vpn,
            int wifiRssi,
            int linkDownstreamKbps,
            int linkUpstreamKbps
    ) {
        this.connected = connected;
        this.type = type != null ? type : NetworkType.UNKNOWN;
        this.metered = metered;
        this.validated = validated;
        this.vpn = vpn;
        this.wifiRssi = wifiRssi;
        this.linkDownstreamKbps = linkDownstreamKbps;
        this.linkUpstreamKbps = linkUpstreamKbps;
    }

    public boolean isConnected() {
        return connected;
    }

    public NetworkType getType() {
        return type;
    }

    public boolean isMetered() {
        return metered;
    }

    public boolean isValidated() {
        return validated;
    }

    public boolean isVpn() {
        return vpn;
    }

    public int getWifiRssi() {
        return wifiRssi;
    }

    public boolean hasWifiRssi() {
        return wifiRssi != Integer.MIN_VALUE;
    }

    public int getLinkDownstreamKbps() {
        return linkDownstreamKbps;
    }

    public int getLinkUpstreamKbps() {
        return linkUpstreamKbps;
    }
}