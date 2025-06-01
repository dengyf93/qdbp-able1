package com.gitee.qdbp.able.map.merge;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeMode;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeOptions;
import com.gitee.qdbp.able.map.merge.MapMerger.MergeUtils;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 合并工具类
 *
 * @author zhaohuihua
 * @version 20250531
 */
class MapMergeUtils implements MergeUtils {

    /** 默认实例 **/
    public static final MapMergeUtils defaults = new MapMergeUtils();

    @Override
    public int findObjectInList(Object object, List<?> list, List<String> fieldNames) {
        return MapTools.findInList(object, list, fieldNames);
    }

    /** 根据字符串转换为合并选项Map **/
    // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
    @Override
    public Map<String, Object> optionsWith(String string) {
        MergeMode mode = MergeMode.of(string);
        // jdk7不能使用MapTools.create()
        if (mode != null) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("mode", string);
            return map;
        } else {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("key", string);
            return map;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void insertMergeOptions(List<?> list, String optionField, MergeOptions options) {
        if (VerifyTools.isBlank(optionField)) {
            return;
        }
        Map<String, Object> older = findMergeOptions(null, list, optionField);
        if (older != null) {
            // 已存在, 不添加
            return;
        }
        Map<String, Object> merge = options.exportAsMap();
        if (options.getListMergeMode() != null) {
            merge.put("mode", options.getListMergeMode().name().toLowerCase());
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(optionField, merge);
        ((List<Object>) list).add(0, map);
    }

    @Override
    public Map<String, Object> clearMergeOptions(List<?> list, String optionField) {
        return doFindMergeOptions(null, list, optionField, true);
    }

    @Override
    public Map<String, Object> findMergeOptions(String fieldPath, List<?> list, String optionField) {
        return doFindMergeOptions(fieldPath, list, optionField, false);
    }

    protected Map<String, Object> doFindMergeOptions(String fieldPath, List<?> list, String optionField,
            boolean clear) {
        if (VerifyTools.isBlank(list) || VerifyTools.isBlank(optionField)) {
            return null;
        }
        Iterator<?> iterator = list.iterator();
        Object options = null;
        while (iterator.hasNext()) {
            Object item = iterator.next();
            if (item instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) item;
                if (map.containsKey(optionField)) {
                    Object value = clear ? map.remove(optionField) : map.get(optionField);
                    if (options == null) {
                        // 只取第1个
                        options = value;
                    }
                    if (clear && map.isEmpty()) {
                        iterator.remove();
                    }
                }
            }
        }
        if (options == null) {
            return null;
        }
        if (options instanceof String) {
            return this.optionsWith((String) options);
        } else if (options instanceof Map) {
            return MapTools.toJsonMap((Map<?, ?>) options);
        } else {
            return null;
        }
    }
}
