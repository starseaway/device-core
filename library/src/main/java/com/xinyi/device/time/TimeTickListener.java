package com.xinyi.device.time;

/**
 * 系统分钟跳动回调
 *
 * <p> 对应 {@link android.content.Intent#ACTION_TIME_TICK}，约每分钟触发一次 </p>
 *
 * @author 新一
 * @date 2026/7/31 15:18
 */
public interface TimeTickListener {

    /**
     * 系统时间进入新的一分钟
     */
    void onTimeTick();
}