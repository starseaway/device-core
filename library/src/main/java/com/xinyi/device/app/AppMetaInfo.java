package com.xinyi.device.app;

import android.content.pm.ApplicationInfo;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.xinyi.device.DeviceContext;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 应用包元数据查询
 *
 * <p> 负责封装安装来源、签名摘要、版本与系统应用属性等只读信息 </p>
 *
 * @author 新一
 * @date 2026/7/31 17:10
 */
public final class AppMetaInfo {

    /**
     * 工具类，禁止实例化
     */
    private AppMetaInfo() { }

    /**
     * 读取当前应用元数据快照
     *
     * @return 元数据快照；失败时返回空字段快照
     */
    @NonNull
    public static AppMetaSnapshot getAppMetaSnapshot() {
        return getAppMetaSnapshot(DeviceContext.getPackageName());
    }

    /**
     * 读取指定包名的元数据快照
     *
     * @param packageName 包名
     * @return 元数据快照；包不存在时返回空字段快照
     */
    @NonNull
    public static AppMetaSnapshot getAppMetaSnapshot(@NonNull String packageName) {
        PackageManager packageManager = DeviceContext.getPackageManager();
        try {
            PackageInfo packageInfo = getPackageInfo(packageManager, packageName);
            if (packageInfo == null) {
                return emptySnapshot(packageName);
            }
            long versionCode = readVersionCode(packageInfo);
            String installer = readInstallerPackageName(packageManager, packageName);
            boolean systemApp = isSystemAppFlag(packageInfo.applicationInfo);
            List<String> fingerprints = readSigningSha256(packageManager, packageName, packageInfo);
            return new AppMetaSnapshot(
                    packageName,
                    packageInfo.versionName,
                    versionCode,
                    installer,
                    packageInfo.firstInstallTime,
                    packageInfo.lastUpdateTime,
                    systemApp,
                    fingerprints
            );
        } catch (Exception ignored) {
            return emptySnapshot(packageName);
        }
    }

    /**
     * 获取安装来源包名
     *
     * @param packageName 目标包名
     * @return 安装来源；不可用时为空字符串
     */
    @NonNull
    public static String getInstallerPackageName(@NonNull String packageName) {
        return getAppMetaSnapshot(packageName).getInstallerPackageName();
    }

    /**
     * 获取签名证书 SHA-256 列表
     *
     * @param packageName 目标包名
     * @return SHA-256 十六进制列表；不可用时为空列表
     */
    @NonNull
    public static List<String> getSigningSha256(@NonNull String packageName) {
        return getAppMetaSnapshot(packageName).getSigningSha256();
    }

    /**
     * 是否系统应用
     *
     * @param packageName 目标包名
     */
    public static boolean isSystemApp(@NonNull String packageName) {
        return getAppMetaSnapshot(packageName).isSystemApp();
    }

    /**
     * 读取包信息，按系统版本选择签名相关 flag
     *
     * @param packageManager 包管理器
     * @param packageName 包名
     */
    @Nullable
    private static PackageInfo getPackageInfo(PackageManager packageManager, String packageName)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
        }
        // noinspection deprecation
        return packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
    }

    /**
     * 读取版本号，兼容 long / int 两种 API
     *
     * @param packageInfo 包信息
     */
    private static long readVersionCode(PackageInfo packageInfo) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return packageInfo.getLongVersionCode();
        }
        // noinspection deprecation
        return packageInfo.versionCode;
    }

    /**
     * 读取安装来源包名
     *
     * @param packageManager 包管理器
     * @param packageName 目标包名
     * @return 安装来源；不可用时为空字符串
     */
    private static String readInstallerPackageName(PackageManager packageManager, String packageName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                InstallSourceInfo sourceInfo = packageManager.getInstallSourceInfo(packageName);
                if (sourceInfo.getInstallingPackageName() != null) {
                    return sourceInfo.getInstallingPackageName();
                }
            }
            // noinspection deprecation
            String installer = packageManager.getInstallerPackageName(packageName);
            return installer != null ? installer : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * 根据 ApplicationInfo 判断是否系统应用
     *
     * @param applicationInfo 应用信息，可为 null
     */
    private static boolean isSystemAppFlag(@Nullable ApplicationInfo applicationInfo) {
        if (applicationInfo == null) {
            return false;
        }
        return (applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
    }

    /**
     * 计算签名证书的 SHA-256 摘要列表
     *
     * @param packageManager 包管理器
     * @param packageName 包名
     * @param packageInfo 已读取的包信息
     * @return 大写十六进制摘要；失败时返回空列表
     */
    private static List<String> readSigningSha256(PackageManager packageManager, String packageName, PackageInfo packageInfo) {
        List<String> result = new ArrayList<>();
        try {
            Signature[] signatures = resolveSignatures(packageManager, packageName, packageInfo);
            if (signatures == null) {
                return result;
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Signature signature : signatures) {
                byte[] hash = digest.digest(signature.toByteArray());
                result.add(toHex(hash));
                digest.reset();
            }
        } catch (Exception ignored) {
            // 保持空列表
        }
        return result;
    }

    /**
     * 解析用于校验的签名证书集合
     *
     * @param packageManager 包管理器
     * @param packageName 包名
     * @param packageInfo 已读取的包信息
     * @return 签名数组；不可用时返回 null
     */
    @Nullable
    private static Signature[] resolveSignatures(PackageManager packageManager, String packageName, PackageInfo packageInfo) throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageInfo info = packageInfo;
            if (info.signingInfo == null) {
                info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
            }
            SigningInfo signingInfo = info.signingInfo;
            if (signingInfo == null) {
                return null;
            }
            if (signingInfo.hasMultipleSigners()) {
                return signingInfo.getApkContentsSigners();
            }
            return signingInfo.getSigningCertificateHistory();
        }
        // noinspection deprecation
        return packageInfo.signatures;
    }

    /**
     * 将字节数组转为大写十六进制字符串
     *
     * @param bytes 原始字节
     */
    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            builder.append(String.format(Locale.US, "%02X", value));
        }
        return builder.toString();
    }

    /**
     * 构造读取失败时的空快照
     *
     * @param packageName 包名
     */
    @NonNull
    private static AppMetaSnapshot emptySnapshot(String packageName) {
        return new AppMetaSnapshot(packageName, "", -1L, "",
                0L, 0L, false, null);
    }
}