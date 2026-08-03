package com.xinyi.device.thermal;

/**
 * 热状态变化监听回调
 *
 * @author 新一
 * @date 2026/7/31 14:36
 */
public interface ThermalStatusListener {

    /**
     * 热状态发生变化
     *
     * @param status 最新热状态
     */
    void onThermalStatusChanged(ThermalStatus status);
}
