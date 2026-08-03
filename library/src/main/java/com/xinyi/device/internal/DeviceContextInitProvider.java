package com.xinyi.device.internal;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.xinyi.device.DeviceContext;

/**
 * 自动初始化 {@link DeviceContext}
 *
 * <p>
 *   通过 Manifest 合并注入，避免业务方遗漏手动 init；
 *   仍可显式调用 {@link DeviceContext#init}。
 * </p>
 *
 * @author 新一
 * @date 2026/7/31 10:50
 */
public final class DeviceContextInitProvider extends ContentProvider {

    /**
     * 随应用启动自动执行，完成 {@link DeviceContext} 初始化
     *
     * @return 始终返回 true
     */
    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context != null) {
            DeviceContext.init(context);
        }
        return true;
    }

    /**
     * 空实现，本 Provider 不提供数据查询能力
     */
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        return null;
    }

    /**
     * 空实现，本 Provider 不提供 MIME 类型
     */
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    /**
     * 空实现，本 Provider 不支持插入
     */
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    /**
     * 空实现，本 Provider 不支持删除
     */
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        return 0;
    }

    /**
     * 空实现，本 Provider 不支持更新
     */
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }
}
