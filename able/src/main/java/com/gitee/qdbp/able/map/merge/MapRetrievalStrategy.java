package com.gitee.qdbp.able.map.merge;

import com.gitee.qdbp.able.map.merge.MapMerger.RetrievalStrategy;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 取值策略
 *
 * @author zhaohuihua
 * @version 20250531
 */
class MapRetrievalStrategy implements RetrievalStrategy {

    /** 默认实例 **/
    public static final MapRetrievalStrategy defaults = new MapRetrievalStrategy();

    /** 决定新的字段值 (提供外部介入途径) **/
    @Override
    public Object resolveNewValue(String fieldPath, Object newer) {
        return resolveNewValue(fieldPath, null, newer);
    }

    /** 决定旧的字段值 (提供外部介入途径) **/
    @Override
    public Object resolveOldValue(String fieldPath, Object older) {
        return resolveOldValue(fieldPath, older, null);
    }

    /** 决定新的字段值 (提供外部介入途径) **/
    @Override
    public <T> Object resolveNewValue(String fieldPath, T older, T newer) {
        return ConvertTools.tryCopyObject(newer);
    }

    /** 决定旧的字段值 (提供外部介入途径) **/
    @Override
    public <T> Object resolveOldValue(String fieldPath, T older, T newer) {
        return ConvertTools.tryCopyObject(older);
    }
}
