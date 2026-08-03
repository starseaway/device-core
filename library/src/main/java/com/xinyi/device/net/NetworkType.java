package com.xinyi.device.net;

/**
 * 当前活跃网络类型
 *
 * @author 新一
 * @date 2026/7/31 11:55
 */
public enum NetworkType {

    /**
     * 无网络
     */
    NONE,

    /**
     * Wi-Fi
     */
    WIFI,

    /**
     * 移动数据
     */
    CELLULAR,

    /**
     * 有线以太网
     */
    ETHERNET,

    /**
     * 蓝牙网络共享
     */
    BLUETOOTH,

    /**
     * VPN（作为主传输呈现时）
     */
    VPN,

    /**
     * 其他已知传输
     */
    OTHER,

    /**
     * 无法识别
     */
    UNKNOWN
}