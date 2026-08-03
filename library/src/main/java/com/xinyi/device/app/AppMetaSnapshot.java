package com.xinyi.device.app;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * 应用包元数据快照
 *
 * @author 新一
 * @date 2026/7/31 17:17
 */
public final class AppMetaSnapshot {

    /**
     * 包名
     */
    @NonNull
    private final String packageName;

    /**
     * 版本名；不可用时为空字符串
     */
    @NonNull
    private final String versionName;

    /**
     * 版本号；不可用时为 -1
     */
    private final long versionCode;

    /**
     * 安装来源包名；不可用时为空字符串
     */
    @NonNull
    private final String installerPackageName;

    /**
     * 首次安装时间（毫秒时间戳）；不可用时为 0
     */
    private final long firstInstallTime;

    /**
     * 最近更新时间（毫秒时间戳）；不可用时为 0
     */
    private final long lastUpdateTime;

    /**
     * 是否系统应用
     */
    private final boolean systemApp;

    /**
     * 签名证书 SHA-256 列表（大写十六进制）；不可用时为空列表
     */
    @NonNull
    private final List<String> signingSha256;

    /**
     * 构造函数
     */
    public AppMetaSnapshot(
            @Nullable String packageName,
            @Nullable String versionName,
            long versionCode,
            @Nullable String installerPackageName,
            long firstInstallTime,
            long lastUpdateTime,
            boolean systemApp,
            @Nullable List<String> signingSha256
    ) {
        this.packageName = packageName != null ? packageName : "";
        this.versionName = versionName != null ? versionName : "";
        this.versionCode = versionCode;
        this.installerPackageName = installerPackageName != null ? installerPackageName : "";
        this.firstInstallTime = firstInstallTime;
        this.lastUpdateTime = lastUpdateTime;
        this.systemApp = systemApp;
        this.signingSha256 = signingSha256 != null
                ? Collections.unmodifiableList(signingSha256)
                : Collections.emptyList();
    }

    /**
     * @return 包名
     */
    @NonNull
    public String getPackageName() {
        return packageName;
    }

    /**
     * @return 版本名；不可用时为空字符串
     */
    @NonNull
    public String getVersionName() {
        return versionName;
    }

    /**
     * @return 版本号；不可用时为 -1
     */
    public long getVersionCode() {
        return versionCode;
    }

    /**
     * @return 安装来源包名；不可用时为空字符串
     */
    @NonNull
    public String getInstallerPackageName() {
        return installerPackageName;
    }

    /**
     * @return 首次安装时间（毫秒时间戳）；不可用时为 0
     */
    public long getFirstInstallTime() {
        return firstInstallTime;
    }

    /**
     * @return 最近更新时间（毫秒时间戳）；不可用时为 0
     */
    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    /**
     * @return 是否系统应用
     */
    public boolean isSystemApp() {
        return systemApp;
    }

    /**
     * @return 签名证书 SHA-256 列表（大写十六进制）；不可用时为空列表
     */
    @NonNull
    public List<String> getSigningSha256() {
        return signingSha256;
    }
}
