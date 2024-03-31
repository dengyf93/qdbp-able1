package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.tools.compare.CompareTools;
import com.gitee.qdbp.tools.utils.MapTools.MergeMode;
import com.gitee.qdbp.tools.utils.MapTools.MergeOptions;

/**
 * Map合并工具类
 *
 * @author zhaohuihua
 * @version 20240316
 * @since 5.6.20240316
 */
class MapMerging {

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    public static Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b) {
        return merging(a, b, new MergeOptions());
    }

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    public static Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b, MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return new LinkedHashMap<>();
        }
        options = options != null ? options : new MergeOptions();
        Map<String, Object> result = doMergeMaps(null, a, b, options);
        if (VerifyTools.isNoneBlank(options.getOptionField())) {
            doRecursiveClearMergeOptions(result, options);
        }
        return result;
    }

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    public static List<?> merging(Collection<?> a, Collection<?> b) {
        return merging(a, b, new MergeOptions());
    }

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    public static List<?> merging(Collection<?> a, Collection<?> b, MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return new ArrayList<>();
        }
        options = options != null ? options : new MergeOptions();
        List<?> results;
        if (VerifyTools.isBlank(a)) {
            results = new ArrayList<>(options.resolveNewValue(null, b));
        } else if (b != null && b.isEmpty() && options.getListMergeMode() == MergeMode.OVERRIDE) {
            // 覆盖模式下b是空数组应返回b
            results = new ArrayList<>(options.resolveNewValue(null, b));
        } else if (VerifyTools.isBlank(b)) {
            results = new ArrayList<>(options.resolveOldValue(null, a));
        } else {
            results = doMergeNotNullCollections(null, a, b, options);
        }
        if (VerifyTools.isNoneBlank(options.getOptionField())) {
            doRecursiveClearMergeOptions(results, options);
        }
        return results;
    }

    private static Map<String, Object> doMergeMaps(String parentPath, Map<String, Object> a, Map<String, Object> b,
            MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return options.resolveNewValue(parentPath, b);
        } else if (VerifyTools.isBlank(a)) {
            return options.resolveNewValue(parentPath, b);
        } else if (VerifyTools.isBlank(b)) {
            return options.resolveOldValue(parentPath, a);
        } else {
            Map<String, Object> result = new LinkedHashMap<>();
            Collection<String> keys = doMergeNotNullKeys(a.keySet(), b.keySet());
            for (String key : keys) {
                String fieldPath = StringTools.concat('.', parentPath, key);
                if (a.containsKey(key) && b.containsKey(key)) {
                    result.put(key, doMergeValue(fieldPath, a.get(key), b.get(key), options));
                } else if (!a.containsKey(key)) {
                    result.put(key, options.resolveNewValue(fieldPath, b.get(key)));
                } else if (!b.containsKey(key)) {
                    result.put(key, options.resolveOldValue(fieldPath, a.get(key)));
                }
            }
            return result;
        }
    }

    private static Object doMergeValue(String field, Object a, Object b, MergeOptions options) {
        if (VerifyTools.isBlank(a)) {
            return options.resolveNewValue(field, b);
        } else if (options.isForceNullValue(b)) {
            return options.resolveNewValue(field, a, null);
        } else if (VerifyTools.isBlank(b)) {
            return options.resolveOldValue(field, a);
        }
        if (a instanceof Map && b instanceof Map) {
            return doMergeMaps(field, MapTools.toJsonMap((Map<?, ?>) a), MapTools.toJsonMap((Map<?, ?>) b), options);
        }
        if (a instanceof Collection || b instanceof Collection) {
            return doMergeNotNullCollections(field, ConvertTools.parseList(a), ConvertTools.parseList(b), options);
        } else {
            return options.resolveNewValue(field, a, b);
        }
    }

    /** 合并MapKeys的内部方法 (ac/bc都不为空) **/
    private static Collection<String> doMergeNotNullKeys(Collection<String> ac, Collection<String> bc) {
        List<String> a = new ArrayList<>(ac);
        List<String> b = new ArrayList<>(bc);
        int bi = 0;
        List<String> result = new ArrayList<>();
        for (String aItem : a) {
            int bIndex = b.indexOf(aItem);
            result.add(bIndex < 0 ? aItem : b.get(bi));
        }
        for (; bi < b.size(); bi++) {
            String bItem = b.get(bi);
            result.add(bItem);
        }
        return result;
    }

    /** 合并数组的内部方法 (ac/bc都不为空) **/
    private static List<?> doMergeNotNullCollections(String field, Collection<?> ac, Collection<?> bc,
            MergeOptions defaults) {
        List<?> a = new ArrayList<>(ConvertTools.tryCopyObject(ac));
        List<?> b = new ArrayList<>(ConvertTools.tryCopyObject(bc));
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        MergeOptions options = defaults.findMergeOptions(a, b, false);
        MergeMode mergeMode = options.getListMergeMode();
        if (mergeMode == MergeMode.OVERRIDE) {
            return doSortCollections(b, options.getListOrderBy());
        }
        List<?> result;
        if (mergeMode == MergeMode.APPEND) {
            result = doMergeListForPend(field, true, a, b, options);
        } else if (mergeMode == MergeMode.PREPEND) {
            result = doMergeListForPend(field, false, a, b, options);
        } else {
            result = doMergeListForAuto(field, a, b, options);
        }
        // 排序
        return doSortCollections(result, options.getListOrderBy());
    }

    private static List<?> doSortCollections(List<?> collection, Orderings orderBy) {
        if (VerifyTools.isBlank(collection) || orderBy == null) {
            return collection;
        }
        List<Map<String, Object>> maps = new ArrayList<>();
        for (Object item : collection) {
            if (item == null) {
                maps.add(null);
            } else if (VerifyTools.isPlainObject(item)) {
                maps.add(JsonTools.beanToMap(item));
            } else {
                // 存在非map对象, 无法排序
                return collection;
            }
        }
        // 排序
        CompareTools.sort(maps, orderBy, true);
        return maps;
    }

    /** 交织合并两个数组 **/
    // q,w,e,r,t + w,s,x,e,t = q,w,s,x,e,r,t
    private static List<?> doMergeListForAuto(String field, List<?> a, List<?> b, MergeOptions options) {
        int bi = 0;
        List<Object> result = new ArrayList<>();
        for (Object aItem : a) {
            if (options.isMergeOptions(aItem)) {
                continue;
            }
            int bIndex = options.findInList(aItem, b);
            if (bIndex < 0) {
                result.add(aItem);
            } else {
                for (; bi <= bIndex; bi++) {
                    String fieldKey = StringTools.concat('.', field, "[" + result.size() + "]");
                    Object bItem = b.get(bi);
                    if (!options.isMergeOptions(bItem)) {
                        result.add(doMergeValue(fieldKey, aItem, bItem, options));
                    }
                }
            }
        }
        for (; bi < b.size(); bi++) {
            Object bItem = b.get(bi);
            if (!options.isMergeOptions(bItem)) {
                result.add(bItem);
            }
        }
        return result;
    }

    /** 追加合并两个数组 **/
    // 向后追加: q,w,e,r,t + w,s,x,e,t = q,w,e,r,t,s,x
    // 向前追加: q,w,e,r,t + w,s,x,e,t = s,x,q,w,e,r,t
    private static List<?> doMergeListForPend(String field, boolean append, List<?> a, List<?> b,
            MergeOptions options) {
        if (a.isEmpty()) {
            return b;
        } else if (b.isEmpty()) {
            return a;
        }
        // 以追加方式合并两个列表, b列表在a列表中不存在的数据, 追加到a列表的前面或后面
        List<Object> result = new ArrayList<>();
        for (Object aItem : a) {
            if (!options.isMergeOptions(aItem)) {
                result.add(aItem);
            }
        }
        // 查找b列表在a列表中不存在的数据
        List<Object> temp = new ArrayList<>();
        for (Object bItem : b) {
            if (options.isMergeOptions(bItem)) {
                continue;
            }
            int index = options.findInList(bItem, result);
            if (index < 0) {
                temp.add(bItem);
            } else {
                String fieldKey = StringTools.concat('.', field, "[" + index + "]");
                Object aItem = result.get(index);
                temp.add(doMergeValue(fieldKey, aItem, bItem, options));
            }
        }
        if (!temp.isEmpty()) {
            // 追加到a列表的前面或后面
            if (append) {
                result.addAll(temp);
            } else {
                result.addAll(0, temp);
            }
        }
        return result;
    }

    /** 递归清除合并选项 **/
    private static void doRecursiveClearMergeOptions(Map<String, Object> object, MergeOptions defaults) {
        if (VerifyTools.isBlank(object)) {
            return;
        }
        object.remove(defaults.getOptionField());
        for (Map.Entry<String, Object> entry : object.entrySet()) {
            if (entry.getValue() instanceof Map) {
                Map<String, Object> child = MapTools.toJsonMap((Map<?, ?>) entry.getValue());
                doRecursiveClearMergeOptions(child, defaults);
                entry.setValue(child);
            } else if (VerifyTools.isCollection(entry.getValue())) {
                List<?> list = ConvertTools.parseList(entry.getValue());
                doRecursiveClearMergeOptions(list, defaults);
            }
        }
    }

    /** 递归清除合并选项 **/
    private static void doRecursiveClearMergeOptions(List<?> objects, MergeOptions defaults) {
        if (VerifyTools.isBlank(objects)) {
            return;
        }
        for (Object object : objects) {
            if (object != null && !(object instanceof Map)) {
                return;
            }
        }

        List<Map<String, Object>> maps = MapTools.toJsonMaps(objects);
        MergeOptions options = defaults.findMergeOptions(maps, true);
        if (options != null && options.getListOrderBy() != null) {
            CompareTools.sort(maps, options.getListOrderBy(), true);
        }
        for (Map<String, Object> map : maps) {
            if (map != null) {
                doRecursiveClearMergeOptions(map, options);
            }
        }
    }
}
