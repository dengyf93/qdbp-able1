package com.gitee.qdbp.able.map.merge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.tools.compare.CompareTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * Map合并工具类
 *
 * @author zhaohuihua
 * @version 20240316
 * @since 5.7.240330
 */
class MapMergeInstance implements MapMerger {

    /** 注册中心 **/
    private final MergeRegistry registry;

    /** 构造函数 **/
    public MapMergeInstance(MergeRegistry registry) {
        this.registry = registry;
    }

    @Override
    public MergeRegistry registry() {
        return registry;
    }

    @Override
    public MapMergeInstance copy() {
        return new MapMergeInstance(registry.copy());
    }

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    @Override
    public Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b, MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return new LinkedHashMap<>();
        }
        options = options != null ? options : registry.getConfigOptions();
        Map<String, Object> result;
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            result = ConvertTools.deepCopyObject(b);
        } else if (VerifyTools.isBlank(a)) {
            result = ConvertTools.deepCopyObject(b);
        } else if (VerifyTools.isBlank(b)) {
            result = ConvertTools.deepCopyObject(a);
        } else {
            result = doMergeNotNullMaps(null, a, b, options);
        }
        if (VerifyTools.isNoneBlank(options.getOptionField())) {
            doRecursiveClearMergeOptions(result, options);
        }
        return result;
    }

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    public List<?> merging(Collection<?> a, Collection<?> b, MergeOptions options) {
        if (VerifyTools.isBlank(a) && VerifyTools.isBlank(b)) {
            return new ArrayList<>();
        }
        options = options != null ? options : registry.getConfigOptions();
        List<?> results;
        if (VerifyTools.isBlank(a)) {
            results = new ArrayList<>(ConvertTools.deepCopyObject(b));
        } else if (b != null && b.isEmpty() && options.getListMergeMode() == MergeMode.OVERRIDE) {
            // 覆盖模式下b是空数组应返回b
            results = new ArrayList<>(ConvertTools.deepCopyObject(b));
        } else if (VerifyTools.isBlank(b)) {
            results = new ArrayList<>(ConvertTools.deepCopyObject(a));
        } else {
            results = doMergeNotNullCollections(null, a, b, options);
        }
        if (VerifyTools.isNoneBlank(options.getOptionField())) {
            doRecursiveClearMergeOptions(results, options);
        }
        return results;
    }

    private Object doMergeValue(String field, Object a, Object b, MergeOptions options) {
        RetrievalStrategy strategy = registry().getRetrievalStrategy();
        if (options.isForceNullValue(b)) {
            // 如果强制覆盖为空值则设置为null, 此场景优先级最高
            return strategy.resolveNewValue(field, a, null);
        } else if (VerifyTools.isBlank(a)) {
            return strategy.resolveNewValue(field, b);
        } else if (VerifyTools.isBlank(b)) {
            return strategy.resolveOldValue(field, a);
        }
        if (a instanceof Map && b instanceof Map) {
            Map<String, Object> am = MapTools.toJsonMap((Map<?, ?>) a);
            Map<String, Object> bm = MapTools.toJsonMap((Map<?, ?>) b);
            return doMergeNotNullMaps(field, am, bm, options);
        } else if (VerifyTools.isCollection(a) || VerifyTools.isCollection(b)) {
            List<Object> ac = ConvertTools.parseList(a);
            List<Object> bc = ConvertTools.parseList(b);
            return doMergeNotNullCollections(field, ac, bc, options);
        } else {
            return strategy.resolveNewValue(field, a, b);
        }
    }

    /** 交织合并MapKeys的内部方法 (ac/bc都不为空) **/
    private Collection<String> doMergeNotNullKeys(Collection<String> ac, Collection<String> bc) {
        List<String> a = new ArrayList<>(ac);
        List<String> b = new ArrayList<>(bc);
        int bi = 0;
        Set<String> result = new LinkedHashSet<>();
        for (String aItem : a) {
            int bIndex = b.indexOf(aItem);
            if (bIndex < 0) {
                result.add(aItem);
            } else {
                for (; bi <= bIndex; bi++) {
                    result.add(b.get(bi));
                }
            }
        }
        for (; bi < b.size(); bi++) {
            result.add(b.get(bi));
        }
        return result;
    }

    /** 合并Map的内部方法 (a/b都不为空) **/
    private Map<String, Object> doMergeNotNullMaps(String parentPath,
            Map<String, Object> a, Map<String, Object> b, MergeOptions options) {
        Map<String, Object> result = new LinkedHashMap<>();
        Collection<String> keys = doMergeNotNullKeys(a.keySet(), b.keySet());
        StringMatcher ignore = options.getIgnoreFieldMatcher();
        RetrievalStrategy strategy = registry().getRetrievalStrategy();
        for (String key : keys) {
            String fieldPath = StringTools.concatFieldPaths(parentPath, key);
            if (ignore != null && ignore.matches(fieldPath)) {
                continue;
            }
            if (a.containsKey(key) && b.containsKey(key)) {
                result.put(key, doMergeValue(fieldPath, a.get(key), b.get(key), options));
            } else if (!a.containsKey(key)) {
                result.put(key, strategy.resolveNewValue(fieldPath, b.get(key)));
            } else if (!b.containsKey(key)) {
                result.put(key, strategy.resolveOldValue(fieldPath, a.get(key)));
            }
        }
        return result;
    }

    /** 合并数组的内部方法 (ac/bc都不为空) **/
    private List<?> doMergeNotNullCollections(String field, Collection<?> ac, Collection<?> bc,
            MergeOptions defaults) {
        List<?> a = new ArrayList<>(ConvertTools.tryCopyObject(ac));
        List<?> b = new ArrayList<>(ConvertTools.tryCopyObject(bc));
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        MergeOptions.Finder finder = registry().getMergeOptionFinder();
        MergeOptions options = finder.findMergeOptions(field, a, b, defaults);
        if (options.getCustomization() != null) {
            MergeOptions temp = options.getCustomization().resolve(field, options);
            options = temp != null ? temp : options;
        }
        MergeMode mergeMode = options.getListMergeMode();
        if (mergeMode == MergeMode.OVERRIDE) {
            return doSortCollections(b, options.getListOrderBy());
        }
        List<?> result;
        if (mergeMode == MergeMode.APPEND) {
            result = doMergeNotNullListForAppend(field, a, b, options);
        } else if (mergeMode == MergeMode.PREPEND) {
            result = doMergeNotNullListForPrepend(field, a, b, options);
        } else {
            result = doMergeNotNullListForAuto(field, a, b, options);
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

    /**
     * 交织合并, a/b数组, 以b为准, a的元素向其中插入<br>
     * q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,w,s,x,e,r,t,y,u,d,c
     *
     * @param field 字段路径
     * @param a a数组
     * @param b b数组
     * @param options 合并选项
     * @return 新数组
     */
    private List<?> doMergeNotNullListForAuto(String field, List<?> a, List<?> b, MergeOptions options) {
        MergeUtils utils = registry.getMergeUtils();
        RetrievalStrategy strategy = registry.getRetrievalStrategy();
        int bi = 0;
        List<Object> result = new ArrayList<>();
        for (Object aItem : a) {
            if (options.isMergeOptions(aItem)) {
                continue;
            }
            // 查找a在b中的序号
            int bIndex = utils.findObjectInList(aItem, b, options.getListItemKeys());
            if (bIndex < 0) {
                // a在b中不存在
                String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
                result.add(strategy.resolveOldValue(fieldKey, aItem));
                continue;
            }
            // a在b中存在
            // 逐一将b中在匹配序号之前的项加入结果集
            for (; bi <= bIndex; bi++) {
                Object bItem = b.get(bi);
                if (options.isMergeOptions(bItem)) {
                    continue;
                }
                String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
                if (bi == bIndex) {
                    result.add(doMergeValue(fieldKey, aItem, bItem, options));
                    continue;
                }
                // 查找b在a中的序号
                int aIndex = utils.findObjectInList(bItem, a, options.getListItemKeys());
                if (aIndex < 0) {
                    result.add(strategy.resolveNewValue(fieldKey, bItem));
                } else {
                    result.add(doMergeValue(fieldKey, a.get(aIndex), bItem, options));
                }
            }
        }
        for (; bi < b.size(); bi++) {
            Object bItem = b.get(bi);
            if (!options.isMergeOptions(bItem)) {
                String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
                result.add(strategy.resolveNewValue(fieldKey, bItem));
            }
        }
        return result;
    }

    /**
     * 向后追加, b追加到a的后面, 相同的元素合并到b在所在的位置<br>
     * q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,r,y,u,w,s,x,e,t,d,c
     *
     * @param field 字段路径
     * @param a a数组
     * @param b b数组
     * @param options 合并选项
     * @return 新数组
     */
    private List<?> doMergeNotNullListForAppend(String field, List<?> a, List<?> b, MergeOptions options) {
        MergeUtils utils = registry.getMergeUtils();
        RetrievalStrategy strategy = registry.getRetrievalStrategy();
        // 遍历a列表, 不在b列表中的直接添加到结果集中, 在b列表中的添加到sameObjects临时变量中
        List<Object> result = new ArrayList<>();
        // key=bIndex
        Map<Integer, Object> sameObjects = new HashMap<>();
        for (Object aItem : a) {
            if (options.isMergeOptions(aItem)) {
                continue;
            }
            // 从b列表中查找匹配对象
            int bIndex = utils.findObjectInList(aItem, b, options.getListItemKeys());
            if (bIndex >= 0) {
                // 在b列表中的添加到sameObjects临时变量中
                sameObjects.put(bIndex, aItem);
            } else {
                // 不在b列表中的直接添加到结果集中
                String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
                result.add(strategy.resolveOldValue(fieldKey, aItem));
            }
        }
        // 遍历b列表, 逐一添加到结果集中
        for (int i = 0; i < b.size(); i++) {
            Object bItem = b.get(i);
            if (options.isMergeOptions(bItem)) {
                continue;
            }
            String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
            if (!sameObjects.containsKey(i)) {
                result.add(strategy.resolveNewValue(fieldKey, bItem));
            } else {
                Object aItem = sameObjects.get(i);
                result.add(doMergeValue(fieldKey, aItem, bItem, options));
            }
        }
        return result;
    }

    /**
     * 向前追加, b追加到a的前面, 相同的元素合并到b在所在的位置<br>
     * q,w,e,r,t,y,u + w,s,x,e,t,d,c = w,s,x,e,t,d,c,q,r,y,u
     *
     * @param field 字段路径
     * @param a a数组
     * @param b b数组
     * @param options 合并选项
     * @return 新数组
     */
    private List<?> doMergeNotNullListForPrepend(String field, List<?> a, List<?> b, MergeOptions options) {
        MergeUtils utils = registry.getMergeUtils();
        RetrievalStrategy strategy = registry.getRetrievalStrategy();
        // 遍历b列表, 不在a列表中的直接添加到结果集中, 在a列表中的合并后添加到结果集中
        List<Object> result = new ArrayList<>();
        // 记录a列表中已处理掉的元素序号
        Map<Integer, Void> aIndexes = new HashMap<>();
        // 查找b列表在a列表中不存在的数据
        for (Object bItem : b) {
            if (options.isMergeOptions(bItem)) {
                continue;
            }
            // 从a列表中查找匹配对象
            int aIndex = utils.findObjectInList(bItem, a, options.getListItemKeys());
            String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
            if (aIndex < 0) {
                // 不在a列表中的直接添加到结果集中
                result.add(strategy.resolveNewValue(fieldKey, bItem));
            } else {
                // 在a列表中的合并后添加到结果集中
                aIndexes.put(aIndex, null);
                Object aItem = a.get(aIndex);
                result.add(doMergeValue(fieldKey, aItem, bItem, options));
            }
        }
        // 遍历b列表, 将未处理过的元素添加到结果集中
        for (int i = 0; i < a.size(); i++) {
            if (aIndexes.containsKey(i)) {
                // 已处理过, 直接跳过
                continue;
            }
            Object aItem = a.get(i);
            if (options.isMergeOptions(aItem)) {
                continue;
            }
            String fieldKey = StringTools.concatFieldPaths(field, "[" + result.size() + "]");
            result.add(strategy.resolveOldValue(fieldKey, aItem));
        }
        return result;
    }

    /** 递归清除合并选项 **/
    private void doRecursiveClearMergeOptions(Map<String, Object> object, MergeOptions defaults) {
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
    private void doRecursiveClearMergeOptions(List<?> objects, MergeOptions defaults) {
        if (VerifyTools.isBlank(objects)) {
            return;
        }
        for (Object object : objects) {
            if (object != null && !(object instanceof Map)) {
                return;
            }
        }

        List<Map<String, Object>> maps = MapTools.toJsonMaps(objects);
        MergeUtils utils = registry.getMergeUtils();
        Map<String, Object> temp = utils.clearMergeOptions(maps, defaults.getOptionField());
        MergeOptions options = defaults.copyWith(temp);
        if (options == null) {
            options = defaults;
        }
        if (options.getListOrderBy() != null) {
            CompareTools.sort(maps, options.getListOrderBy(), true);
        }
        for (Map<String, Object> map : maps) {
            if (map != null) {
                doRecursiveClearMergeOptions(map, options);
            }
        }
    }
}
