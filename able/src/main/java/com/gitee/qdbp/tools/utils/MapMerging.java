package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.instance.ComplexComparator;
import com.gitee.qdbp.able.instance.MapFieldComparator;
import com.gitee.qdbp.able.jdbc.ordering.OrderType;
import com.gitee.qdbp.able.jdbc.ordering.Ordering;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.tools.utils.MapTools.MergeOptions;
import com.gitee.qdbp.tools.utils.MapTools.MergeMode;

/**
 * Map合并工具类<br>
 * 有很多方法是5.2.16从ConvertTools中独立出来的
 *
 * @author zhaohuihua
 * @version 20240310
 * @since 5.6.20240316
 */
class MapMerging {

    /** 保存数组合并选项的字段名 **/
    private static final String MERGE_OPTION_FIELD = "$merge$";

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    public static Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b) {
        Map<String, Object> result = doMergeMaps(null, a, b);
        doRecursiveClearMergeOptions(result);
        return result;
    }

    /** 合并两个List **/
    public static List<?> merging(Collection<?> a, Collection<?> b) {
        return merging(a, b, null);
    }

    /** 合并两个List **/
    public static List<?> merging(Collection<?> a, Collection<?> b, MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return new ArrayList<>();
        }
        List<?> results;
        if (VerifyTools.isBlank(a)) {
            results = new ArrayList<>(deepCopyObject(b));
        } else if (VerifyTools.isBlank(b)) {
            results = new ArrayList<>(deepCopyObject(a));
        } else {
            results = doMergeCollections(null, a, b, options);
        }
        doRecursiveClearMergeOptions(results);
        return results;
    }

    private static <T> T deepCopyObject(T value) {
        if (value == null) {
            return null;
        } else if (ReflectTools.isPrimitive(value.getClass(), false)) {
            return value;
        } else if (value instanceof Copyable || value instanceof Map || value instanceof Collection) {
            return ConvertTools.deepCopyObject(value);
        } else {
            return value;
        }
    }

    private static Map<String, Object> doMergeMaps(String parentPath, Map<String, Object> a, Map<String, Object> b) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return result;
        } else if (VerifyTools.isBlank(a)) {
            result.putAll(deepCopyObject(b));
            return result;
        } else if (VerifyTools.isBlank(b)) {
            result.putAll(deepCopyObject(a));
            return result;
        } else {
            String mapPath = StringTools.concat('.', parentPath, "mapKey");
            List<?> keys = doMergeCollections(mapPath, null, a.keySet(), b.keySet());
            for (Object item : keys) {
                String key = item.toString();
                if (a.containsKey(key) && b.containsKey(key)) {
                    String fieldPath = StringTools.concat('.', parentPath, key);
                    result.put(key, doMergeValue(fieldPath, a.get(key), b.get(key)));
                } else if (!a.containsKey(key)) {
                    result.put(key, deepCopyObject(b.get(key)));
                } else if (!b.containsKey(key)) {
                    result.put(key, deepCopyObject(a.get(key)));
                }
            }
        }
        return result;
    }

    private static Object doMergeValue(String field, Object a, Object b) {
        if (VerifyTools.isBlank(a)) {
            return deepCopyObject(b);
        } else if (VerifyTools.isBlank(b)) {
            return deepCopyObject(a);
        }
        if (a instanceof Map && b instanceof Map) {
            return doMergeMaps(field, MapTools.toJsonMap((Map<?, ?>) a), MapTools.toJsonMap((Map<?, ?>) b));
        }
        if (a instanceof Collection || b instanceof Collection) {
            return doMergeCollections(field, ConvertTools.parseList(a), ConvertTools.parseList(b));
        } else {
            return b instanceof String && "null".equalsIgnoreCase(b.toString()) ? null : deepCopyObject(b);
        }
    }

    private static List<?> doMergeCollections(String field, Collection<?> ac, Collection<?> bc) {
        return doMergeCollections(field, ac, bc, null);
    }

    private static List<?> doMergeCollections(String field, Collection<?> ac, Collection<?> bc, MergeOptions o) {
        List<?> a = new ArrayList<>(deepCopyObject(ac));
        List<?> b = new ArrayList<>(deepCopyObject(bc));
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        MergeOptions options = findMergeOptions(a, b, false, o);
        if (options.mode == MergeMode.OVERRIDE) {
            return doSortCollections(b, options.orderBy);
        }
        if (a.isEmpty()) {
            return doSortCollections(b, options.orderBy);
        } else if (b.isEmpty()) {
            return doSortCollections(a, options.orderBy);
        }
        List<?> result;
        if (options.mode == MergeMode.APPEND) {
            result = doMergeForPendObjects(field, true, options.keys, a, b);
        } else if (options.mode == MergeMode.PREPEND) {
            result = doMergeForPendObjects(field, false, options.keys, a, b);
        } else {
            result = doMergeListObjects(field, options.keys, a, b);
        }
        // 排序
        return doSortCollections(result, options.orderBy);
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
        sort(maps, orderBy);
        return maps;
    }

    /**
     * 对Map列表进行排序
     *
     * @param list 列表数据
     * @param orderings 排序规则, e.g. Orderings.of("dept desc, birthday asc, name desc");
     */
    private static void sort(List<Map<String, Object>> list, Orderings orderings) {
        if (list == null || list.isEmpty() || orderings == null || orderings.isEmpty()) {
            return;
        }
        if (orderings.size() == 1) {
            list.sort(newMapFieldComparator(orderings.get(0)));
            return;
        }
        // dept desc, birthday asc, name desc
        ComplexComparator<Map<String, Object>> comparator = new ComplexComparator<>();
        for (Ordering ordering : orderings) {
            comparator.addComparator(newMapFieldComparator(ordering));
        }
        list.sort(comparator);
    }

    private static MapFieldComparator<String, Object> newMapFieldComparator(Ordering ordering) {
        String orderBy = ordering.getOrderBy();
        boolean ascending = !OrderType.DESC.equals(ordering.getOrderType());
        return new MapFieldComparator<>(orderBy, true, ascending);
    }

    /** 交织合并两个数组 **/
    // q,w,e,r,t + w,s,x,e,t = q,w,s,x,e,r,t
    private static List<?> doMergeCollections(String field, List<String> keys, Collection<?> ac, Collection<?> bc) {
        List<?> a = new ArrayList<>(ac);
        List<?> b = new ArrayList<>(bc);
        return doMergeListObjects(field, keys, a, b);
    }

    /** 交织合并两个数组 **/
    // q,w,e,r,t + w,s,x,e,t = q,w,s,x,e,r,t
    private static List<?> doMergeListObjects(String field, List<String> keys, List<?> a, List<?> b) {
        if (a.isEmpty()) {
            return b;
        } else if (b.isEmpty()) {
            return a;
        }
        int bi = 0;
        List<Object> result = new ArrayList<>();
        for (Object aItem : a) {
            if (isMergeOptions(aItem)) {
                continue;
            }
            int bIndex = findInList(aItem, b, keys);
            if (bIndex < 0) {
                result.add(aItem);
            } else {
                for (; bi <= bIndex; bi++) {
                    String fieldKey = StringTools.concat('.', field, "[" + result.size() + "]");
                    Object bItem = b.get(bi);
                    if (!isMergeOptions(bItem)) {
                        result.add(doMergeValue(fieldKey, aItem, bItem));
                    }
                }
            }
        }
        for (; bi < b.size(); bi++) {
            Object bItem = b.get(bi);
            if (!isMergeOptions(bItem)) {
                result.add(bItem);
            }
        }
        return result;
    }

    /** 追加合并两个数组 **/
    // 向后追加: q,w,e,r,t + w,s,x,e,t = q,w,e,r,t,s,x
    // 向前追加: q,w,e,r,t + w,s,x,e,t = s,x,q,w,e,r,t
    private static List<?> doMergeForPendObjects(String field, boolean append, List<String> keys, List<?> a,
            List<?> b) {
        if (a.isEmpty()) {
            return b;
        } else if (b.isEmpty()) {
            return a;
        }
        // 以追加方式合并两个列表, b列表在a列表中不存在的数据, 追加到a列表的前面或后面
        List<Object> result = new ArrayList<>();
        for (Object aItem : a) {
            if (!isMergeOptions(aItem)) {
                result.add(aItem);
            }
        }
        // 查找b列表在a列表中不存在的数据
        List<Object> temp = new ArrayList<>();
        for (Object bItem : b) {
            if (isMergeOptions(bItem)) {
                continue;
            }
            int index = findInList(bItem, result, keys);
            if (index < 0) {
                temp.add(bItem);
            } else {
                String fieldKey = StringTools.concat('.', field, "[" + index + "]");
                Object aItem = result.get(index);
                temp.add(doMergeValue(fieldKey, aItem, bItem));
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

    private static int findInList(Object object, List<?> list, List<String> keys) {
        if (!VerifyTools.isPlainObject(object) || VerifyTools.isBlank(keys)) {
            return list.indexOf(object);
        }
        Map<String, Object> amap = JsonTools.beanToMap(object);
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (VerifyTools.equals(object, item)) {
                return i;
            }
            if (VerifyTools.isPlainObject(item)) {
                Map<String, Object> bmap = JsonTools.beanToMap(item);
                if (isMapFieldEquals(amap, bmap, keys)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static boolean isMapFieldEquals(Map<String, Object> amap, Map<String, Object> bmap, List<String> keys) {
        if (VerifyTools.isBlank(keys)) {
            return VerifyTools.equals(amap, bmap);
        }
        for (String key : keys) {
            if (amap.containsKey(key) != bmap.containsKey(key)) {
                return false;
            }
            Object av = amap.get(key);
            Object bv = bmap.get(key);
            if (VerifyTools.notEquals(av, bv)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isMergeOptions(Object object) {
        return object instanceof Map && ((Map<?, ?>) object).containsKey(MERGE_OPTION_FIELD);
    }

    /** 插入合并规则 **/
    // 合并方式, mode支持auto/append/prepend/override
    // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
    @SuppressWarnings("unchecked")
    public static void insertMergeOptions(List<?> list, MergeMode mode, String key, String orderBy) {
        if (findMergeOptions(list, false) == null) {
            Map<String, Object> merge = new LinkedHashMap<>();
            if (mode != null) {
                merge.put("mode", mode.name().toLowerCase());
            }
            if (VerifyTools.isNoneBlank(key)) {
                merge.put("key", key);
            }
            if (VerifyTools.isNoneBlank(orderBy)) {
                merge.put("orderBy", orderBy);
            }
            Map<String, Object> options = new LinkedHashMap<>();
            options.put("$merge$", merge);
            ((List<Object>) list).add(0, options);
        }
    }

    private static MergeOptions findMergeOptions(List<?> a, List<?> b, boolean clear, MergeOptions defaults) {
        MergeOptions options = findMergeOptions(b, clear);
        if (options == null) {
            options = findMergeOptions(a, clear);
        }
        return VerifyTools.nvl(options, defaults, new MergeOptions());
    }

    // 合并方式, mode支持auto/append/prepend/override
    // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
    private static MergeOptions findMergeOptions(List<?> list, boolean clear) {
        if (VerifyTools.isBlank(list)) {
            return null;
        }
        Iterator<?> iterator = list.iterator();
        Object options = null;
        while (iterator.hasNext()) {
            Object item = iterator.next();
            if (item instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) item;
                if (map.containsKey(MERGE_OPTION_FIELD)) {
                    Object value = clear ? map.remove(MERGE_OPTION_FIELD) : map.get(MERGE_OPTION_FIELD);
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
            return MergeOptions.of((String) options);
        } else if (options instanceof Map) {
            return MergeOptions.of(MapTools.toJsonMap((Map<?, ?>) options));
        } else {
            return null;
        }
    }

    private static void doRecursiveClearMergeOptions(Map<String, Object> object) {
        if (VerifyTools.isBlank(object)) {
            return;
        }
        object.remove(MERGE_OPTION_FIELD);
        for (Map.Entry<String, Object> entry : object.entrySet()) {
            if (entry.getValue() instanceof Map) {
                Map<String, Object> child = MapTools.toJsonMap((Map<?, ?>) entry.getValue());
                doRecursiveClearMergeOptions(child);
                entry.setValue(child);
            } else if (VerifyTools.isCollection(entry.getValue())) {
                List<?> list = ConvertTools.parseList(entry.getValue());
                doRecursiveClearMergeOptions(list);
            }
        }
    }

    private static void doRecursiveClearMergeOptions(List<?> objects) {
        if (VerifyTools.isBlank(objects)) {
            return;
        }
        for (Object object : objects) {
            if (object != null && !(object instanceof Map)) {
                return;
            }
        }

        List<Map<String, Object>> maps = MapTools.toJsonMaps(objects);
        MergeOptions options = findMergeOptions(maps, true);
        if (options != null && options.orderBy != null) {
            sort(maps, options.orderBy);
        }
        for (Map<String, Object> map : maps) {
            if (map != null) {
                doRecursiveClearMergeOptions(map);
            }
        }
    }
}
