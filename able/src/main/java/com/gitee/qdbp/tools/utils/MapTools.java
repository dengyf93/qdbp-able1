package com.gitee.qdbp.tools.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.beans.DepthMap;
import com.gitee.qdbp.able.exception.FormFieldException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.function.BaseFunction;
import com.gitee.qdbp.able.jdbc.ordering.Orderings;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.model.entry.EachEntry;
import com.gitee.qdbp.able.model.entry.EntryItem;
import com.gitee.qdbp.able.model.entry.ListEachEntry;
import com.gitee.qdbp.able.model.entry.MapEachEntry;
import com.gitee.qdbp.able.model.reusable.ExpressionMap;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.convert.MapBuilder;
import com.gitee.qdbp.tools.convert.MapBuilder.BuildOptions;
import com.gitee.qdbp.tools.convert.MapBuilder.BuildRegistry;

/**
 * Map工具类<br>
 * 有很多方法是5.2.16从ConvertTools中独立出来的
 *
 * @author zhaohuihua
 * @version 20210410
 * @since 5.2.16
 */
public class MapTools {

    /** 静态工具类私有构造方法 **/
    private MapTools() {
    }

    /** 生成Map对象<br>Map&lt;String, Integer> map = MapTools.create("age", 22); **/
    public static <V> Map<String, V> create(String key, V value) {
        Map<String, V> map = new LinkedHashMap<>();
        map.put(key, value);
        return map;
    }

    /** 生成Map对象<br>Map&lt;String, Number> map = MapTools.create("height", 1.85D, "weight", 65L); **/
    public static <V> Map<String, V> create(String key1, V value1, String key2, V value2) {
        Map<String, V> map = new LinkedHashMap<>();
        map.put(key1, value1);
        map.put(key2, value2);
        return map;
    }

    /** 生成Map对象<br>Map&lt;String, Number> map = MapTools.create("age", 22, "height", 1.85D, "weight", 65L); **/
    public static <V> Map<String, V> create(String key1, V value1, String key2, V value2, String key3, V value3) {
        Map<String, V> map = new LinkedHashMap<>();
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        return map;
    }

    /** 将List中的对象映射为Map **/
    public static <T, S extends T, K> Map<K, T> mapping(Collection<S> list, BaseFunction<? super S, K> keyGetter) {
        Map<K, T> result = new LinkedHashMap<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (S item : list) {
            K key = keyGetter.apply(item);
            if (VerifyTools.isNotBlank(key)) {
                result.put(key, item);
            }
        }
        return result;
    }

    /** 将List中的对象字段映射为Map **/
    public static <T, K, V> Map<K, V> mapping(Collection<T> list,
            BaseFunction<? super T, K> keyGetter, BaseFunction<? super T, V> valueGetter) {
        Map<K, V> result = new LinkedHashMap<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (T item : list) {
            K key = keyGetter.apply(item);
            V value = valueGetter.apply(item);
            if (VerifyTools.isNoneBlank(key, value)) {
                result.put(key, value);
            }
        }
        return result;
    }

    /** 将List中的对象根据Key分组映射为Map **/
    public static <T, S extends T, K> Map<K, List<T>> grouping(Collection<S> list,
            BaseFunction<? super S, K> keyGetter) {
        Map<K, List<T>> result = new LinkedHashMap<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (S item : list) {
            K key = keyGetter.apply(item);
            if (VerifyTools.isNotBlank(key)) {
                if (result.containsKey(key)) {
                    result.get(key).add(item);
                } else {
                    List<T> temp = new ArrayList<>();
                    temp.add(item);
                    result.put(key, temp);
                }
            }
        }
        return result;
    }

    /** 将List中的对象字段映射为Map, 根据Key分组, 收集Value数据 **/
    public static <T, K, V> Map<K, Set<V>> grouping(Collection<T> list,
            BaseFunction<? super T, K> keyGetter, BaseFunction<? super T, V> valueGetter) {
        Map<K, Set<V>> result = new LinkedHashMap<>();
        if (list == null || list.isEmpty()) {
            return result;
        }
        for (T item : list) {
            K key = keyGetter.apply(item);
            V value = valueGetter.apply(item);
            if (VerifyTools.isNoneBlank(key, value)) {
                if (result.containsKey(key)) {
                    result.get(key).add(value);
                } else {
                    Set<V> temp = new LinkedHashSet<>();
                    temp.add(value);
                    result.put(key, temp);
                }
            }
        }
        return result;
    }

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    public static Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b) {
        return MapMerging.merging(a, b);
    }

    /** 合并两个Map, 如果a/b存在相同字段则以b为准 **/
    public static Map<String, Object> merging(Map<String, Object> a, Map<String, Object> b, MergeOptions options) {
        return MapMerging.merging(a, b, options);
    }

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    @SuppressWarnings("unchecked")
    public static <T> List<T> merging(Collection<?> a, Collection<?> b) {
        return (List<T>) MapMerging.merging(a, b);
    }

    /** 合并两个List, 如果a/b存在相同字段则以b为准 **/
    @SuppressWarnings("unchecked")
    public static <T> List<T> merging(Collection<?> a, Collection<?> b, MergeOptions options) {
        return (List<T>) MapMerging.merging(a, b, options);
    }

    /**
     * Map构建参数注册中心<br>
     * 配置自定义字段取值规则:<br>
     * MapTools.buildRegistry().addFieldResolver("date", FieldResolverForDate.defaults);<br>
     * MapTools.buildRegistry().addFieldResolver("render", FieldResolverForRender.defaults);<br>
     *
     * @return 默认注册中心
     */
    public static BuildRegistry buildRegistry() {
        return BuildRegistry.defaults;
    }

    /**
     * 根据模板构建Map
     *
     * @param source 源数据
     * @param template Map模板
     * @return 构建完成的新Map
     */
    public static Map<String, Object> building(Map<String, Object> source, Map<String, Object> template) {
        return MapBuilder.defaults.building(source, null, template, BuildOptions.MODE_A);
    }

    /**
     * 根据模板构建Map
     *
     * @param source 源数据
     * @param dataField 数据字段, 如果不为空, 将会从source中取该字段对应的值作为源数据
     * @param template Map模板
     * @return 构建完成的新Map
     */
    public static Map<String, Object> building(Map<String, Object> source, String dataField,
            Map<String, Object> template) {
        return MapBuilder.defaults.building(source, dataField, template, BuildOptions.MODE_A);
    }

    /**
     * 根据模板构建Map
     *
     * @param source 源数据
     * @param template Map模板
     * @param options 取值选项
     * @return 构建完成的新Map
     */
    public static Map<String, Object> building(Map<String, Object> source, Map<String, Object> template,
            BuildOptions options) {
        return MapBuilder.defaults.building(source, null, template, options);
    }

    /**
     * 根据模板构建Map
     *
     * @param source 源数据
     * @param dataField 数据字段, 如果不为空, 将会从source中取该字段对应的值作为源数据
     * @param template Map模板
     * @param options 取值选项
     * @return 构建完成的新Map
     */
    public static Map<String, Object> building(Map<String, Object> source, String dataField,
            Map<String, Object> template, BuildOptions options) {
        return MapBuilder.defaults.building(source, dataField, template, options);
    }

    /**
     * 收集字段值
     * @param records 原记录
     * @param getter Get方法
     * @return 字段值集合
     * @param <T> 原记录类型
     * @param <R> 字段值类型
     * @since 5.7.240422
     */
    public static <T, R> List<R> findFieldValues(Collection<T> records, BaseFunction<? super T, R> getter) {
        Set<R> fieldValues = new LinkedHashSet<>();
        for (T record : records) {
            R fieldValue = getter.apply(record);
            if (VerifyTools.isNoneBlank(fieldValue)) {
                fieldValues.add(fieldValue);
            }
        }
        return new ArrayList<>(fieldValues);
    }

    /**
     * 获取Map值
     *
     * @param map Map对象
     * @param fieldName 字段名
     * @param useElse 未找到字段值时, 是否尝试使用else作为字段名
     * @return 字段值
     */
    public static Object resolveFieldValue(Map<String, Object> map, String fieldName, boolean useElse) {
        if (fieldName == null) {
            Object value = null;
            if (map.containsKey("null")) {
                value = map.get("null");
            } else if (map.containsKey("NULL")) {
                value = map.get("NULL");
            } else if (map.containsKey("else")) {
                value = map.get("else");
            } else if (map.containsKey("ELSE")) {
                value = map.get("ELSE");
            }
            return value;
        } else if (fieldName.lastIndexOf(',') <= 0) {
            Object value = MapTools.getValue(map, fieldName);
            if (value == null && useElse) {
                if (map.containsKey("else")) {
                    value = map.get("else");
                } else if (map.containsKey("ELSE")) {
                    value = map.get("ELSE");
                }
            }
            return value;
        } else { // 字段值有逗号
            List<String> sourceValues = StringTools.splits(fieldName, ',');
            List<String> targetValues = new ArrayList<>();
            for (String source : sourceValues) {
                Object target = MapTools.getValue(map, source);
                if (target == null && useElse) {
                    if (map.containsKey("else")) {
                        target = map.get("else");
                    } else if (map.containsKey("ELSE")) {
                        target = map.get("ELSE");
                    }
                }
                if (target != null) {
                    targetValues.add(target.toString());
                }
            }
            if (targetValues.isEmpty()) {
                return null;
            } else {
                return ConvertTools.joinToString(targetValues, ", ");
            }
        }
    }

    /**
     * 批量删除KEY
     *
     * @param map Map对象
     * @param keys 待删除的KEY
     * @return 删除的数量
     * @since 5.7.240424
     */
    public static List<String> removeKeys(Map<String, ?> map, String... keys) {
        List<String> removed = new ArrayList<>();
        if (map == null || keys == null) {
            return removed;
        }
        for (String key : keys) {
            if (map.containsKey(key)) {
                map.remove(key);
                removed.add(key);
            }
        }
        return removed;
    }

    /**
     * 批量删除KEY
     *
     * @param map Map对象
     * @param keys 待删除的KEY
     * @return 删除的数量
     * @since 5.7.240424
     */
    public static <K, SK extends K> List<K> removeKeys(Map<K, ?> map, Collection<SK> keys) {
        List<K> removed = new ArrayList<>();
        if (map == null || keys == null) {
            return removed;
        }
        for (K key : keys) {
            if (map.containsKey(key)) {
                map.remove(key);
                removed.add(key);
            }
        }
        return removed;
    }

    /**
     * 根据条件删除KEY
     *
     * @param map Map对象
     * @param function 条件函数
     * @return 删除的数量
     * @since 5.7.240424
     */
    public static <K> List<K> removeKeyIf(Map<K, ?> map, BaseFunction<K, Boolean> function) {
        List<K> removed = new ArrayList<>();
        if (map == null) {
            return removed;
        }
        List<K> keys = new ArrayList<>(map.keySet());
        for (K key : keys) {
            if (function.apply(key)) {
                map.remove(key);
                removed.add(key);
            }
        }
        return removed;
    }

    /**
     * 将Map转换为JsonMap (key转换为String)<br>
     * 如果map本就是以String为Key, 则返回原对象
     *
     * @param map Map对象
     * @return JsonMap
     * @since 5.5.0
     */
    public static Map<String, Object> toJsonMap(Map<?, ?> map) {
        Map<String, Object> result = newMap(map);
        if (map == null) {
            return result;
        }
        boolean changes = false;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (entry.getKey() == null || entry.getKey() instanceof String) {
                result.put((String) entry.getKey(), entry.getValue());
            } else {
                result.put(entry.getKey().toString(), entry.getValue());
                changes = true;
            }
        }
        if (changes) {
            return result;
        } else {
            // 如果完全未做转换, 则返回原对象
            @SuppressWarnings("unchecked")
            Map<String, Object> older = (Map<String, Object>) map;
            return older;
        }
    }

    private static Map<String, Object> newMap(Map<?, ?> old) {
        if (old instanceof LinkedHashMap) {
            return new LinkedHashMap<>();
        } else {
            return new HashMap<>();
        }
    }

    /**
     * 将对象列表转换为JsonMap列表
     *
     * @param list 列表
     * @return JsonMap列表
     * @since 5.5.0
     */
    public static List<Map<String, Object>> toJsonMaps(Collection<?> list) {
        return toJsonMaps(list, true);
    }

    /**
     * 将对象列表转换为JsonMap列表
     *
     * @param list 列表
     * @return JsonMap列表
     * @since 5.5.0
     */
    private static List<Map<String, Object>> toJsonMaps(Collection<?> list, boolean throwOnError) {
        List<Map<String, Object>> results = new ArrayList<>();
        int i = -1;
        boolean changes = !(list instanceof List);
        for (Object item : list) {
            i++;
            if (item == null) {
                results.add(null);
            } else if (item instanceof Map) {
                Map<String, Object> newer = toJsonMap((Map<?, ?>) item);
                results.add(newer);
                if (item != newer) {
                    changes = true;
                }
            } else {
                results.add(parseListItem(item, i, throwOnError));
                changes = true;
            }
        }
        if (changes) {
            return results;
        } else {
            // 如果完全未做转换, 则返回原对象
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> older = (List<Map<String, Object>>) list;
            return older;
        }
    }

    private static Map<String, Object> parseListItem(Object item, int i, boolean throwOnError) {
        if (ReflectTools.isPrimitive(item.getClass(), false)) {
            if (!throwOnError) {
                return null;
            } else {
                String msg = "[" + i + "] " + item.getClass().getSimpleName() + " can't convert to map.";
                throw new ServiceException(ResultCode.SERVER_INNER_ERROR).setDetails(msg);
            }
        }
        if (!throwOnError && !JsonTools.enabled()) {
            return null;
        }
        try {
            return JsonTools.beanToMap(item, true, false);
        } catch (ServiceException e) {
            if (!throwOnError) {
                return null;
            } else {
                if (e.getDetails() == null) {
                    e.setDetails("[" + i + "] " + item.getClass().getSimpleName() + " can't convert to map.");
                } else {
                    e.setDetails("[" + i + "] " + e.getDetails());
                }
                throw e;
            }
        } catch (Exception e) {
            if (!throwOnError) {
                return null;
            } else {
                throw new ServiceException(ResultCode.SERVER_INNER_ERROR)
                        .setDetails("[" + i + "] " + e.getMessage());
            }
        }
    }

    /**
     * 将Map的KEY转换为驼峰名
     *
     * @param data 数据列表
     * @since 5.5.2
     */
    public static void mapKeyToCamel(Map<String, Object> data) {
        if (data == null) {
            return;
        }
        Map<String, Object> temp = newMap(data);
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = entry.getKey();
            temp.put(NamingTools.toCamelString(key), entry.getValue());
        }
        data.clear();
        data.putAll(temp);
    }

    /**
     * 将Map的KEY转换为驼峰名
     *
     * @param data 数据列表
     * @since 5.5.2
     */
    public static void mapKeyToCamel(List<Map<String, Object>> data) {
        if (data == null) {
            return;
        }
        for (Map<String, Object> item : data) {
            mapKeyToCamel(item);
        }
    }

    /**
     * 清除Map中的空值
     *
     * @param map Map对象
     */
    public static void clearBlankValue(Map<?, ?> map) {
        doClearBlankValue(map, false);
    }

    /**
     * 清除Map中的null值
     *
     * @param map Map对象
     */
    public static void clearNullValue(Map<?, ?> map) {
        doClearBlankValue(map, true);
    }

    /**
     * 清除Map中的空值
     *
     * @param map Map对象
     * @param onlyNullValue 是否只清除null值
     */
    private static void doClearBlankValue(Map<?, ?> map, boolean onlyNullValue) {
        if (map == null) {
            return;
        }
        Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<?, ?> entry = iterator.next();
            Object value = entry.getValue();
            if (value instanceof Map) {
                doClearBlankValue((Map<?, ?>) value, onlyNullValue);
            } else if (value instanceof Collection) {
                Collection<?> collection = (Collection<?>) value;
                for (Object item : collection) {
                    if (item instanceof Map) {
                        doClearBlankValue((Map<?, ?>) item, onlyNullValue);
                    }
                }
            }
            if (onlyNullValue ? value == null : VerifyTools.isBlank(value)) {
                iterator.remove();
            }
        }
    }

    /**
     * 解析类似Json的参数: name:zhh;phone:139xxxx8888
     *
     * @param params 类似Json的参数
     * @return Map
     */
    public static Map<String, String> parseJsonLikeParams(String params) {
        List<String> array = StringTools.splits(params, true, true, ';', '\n');
        return parseStringParams(array, ':', null);
    }

    /**
     * 解析请求参数: name=zhh&phone=139xxxx8888
     *
     * @param params 请求参数
     * @return Map
     */
    public static Map<String, String> parseRequestParams(String params) {
        return parseRequestParams(params, null);
    }

    /**
     * 解析请求参数: name=zhh&phone=139xxxx8888&code=&amp;amp;
     *
     * @param params 请求参数
     * @param charset 字符编码: 如果不为空, 将对value执行URLDecoder.decode(value, charset)
     * @return Map
     */
    public static Map<String, String> parseRequestParams(String params, String charset) {
        List<String> array = splitParams(params);
        return parseStringParams(array, '=', charset);
    }

    /**
     * 解析字符串参数: name=zhh&phone=139xxxx8888
     *
     * @param params 请求参数
     * @param separator 分隔符
     * @param charset 字符编码: 如果不为空, 将对value执行URLDecoder.decode(value, charset)
     * @return Map
     */
    private static Map<String, String> parseStringParams(List<String> params, char separator, String charset) {
        Map<String, String> map = new HashMap<>();
        if (params == null) {
            return map;
        }
        for (String item : params) {
            // 不能用StringTools.split('=');
            // 因为有可能存在多个等号: contentType=application/json;charset=UTF-8
            int index = item.indexOf(separator);
            if (index < 0) {
                map.put(item, null);
            } else if (index == 0) {
                map.put(item, "");
            } else {
                String key = item.substring(0, index);
                String value = item.substring(index + 1);
                if (charset != null) {
                    try {
                        value = URLDecoder.decode(value, charset);
                    } catch (UnsupportedEncodingException ignore) {
                    }
                }
                map.put(key, value);
            }
        }
        return map;
    }

    private static List<String> splitParams(String string) {
        if (string == null || string.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> list = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();
        boolean lastIsSplitChar = false;
        for (int i = 0, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (c == '\\' && i < z - 1) {
                char next = string.charAt(++i);
                if (next == '&' || next == '\\') {
                    // 是转义字符 (只加下一字符, 吞掉斜杠)
                    buffer.append(next);
                    lastIsSplitChar = false;
                    continue;
                } else {
                    // 斜杠后面不是转义字符, 补上斜杠, 继续处理下一字符
                    buffer.append(c);
                    c = next;
                }
            }
            if (c == '&') {
                // 判断是不是实体名称
                String entityName = findEntityName(string, i + 1);
                if (entityName != null) {
                    buffer.append(c).append(entityName);
                    lastIsSplitChar = false;
                    i += entityName.length();
                    continue;
                }
                // 遇到分隔符
                list.add(StringTools.trim(buffer.toString()));
                buffer.setLength(0);
                lastIsSplitChar = true;
            } else {
                // 不是分隔符
                buffer.append(c);
                lastIsSplitChar = false;
            }
        }
        if (buffer.length() > 0) {
            list.add(StringTools.trim(buffer.toString()));
            buffer.setLength(0);
        }
        if (lastIsSplitChar) {
            list.add("");
        }
        return list;
    }

    private static String findEntityName(String string, int index) {
        StringBuilder temp = new StringBuilder();
        for (int i = index, z = string.length(); i < z; i++) {
            char c = string.charAt(i);
            if (temp.length() == 0 && c == '#') {
                temp.append(c);
            } else if (c == '$') {
                // isWordChar('$')返回true,但这里不支持$,所以单独处理
                break;
            } else if (StringTools.isWordChar(c)) {
                temp.append(c);
            } else if (c == ';') {
                temp.append(c);
                return temp.toString();
            } else {
                break;
            }
        }
        return null;
    }

    /**
     * 解析请求参数
     *
     * @param params 请求参数, request.getParameterMap()
     * @return Map
     */
    public static Map<String, Object> parseRequestMap(Map<String, String[]> params) {
        Map<String, Object> map = new HashMap<>();
        if (params == null) {
            return map;
        }

        for (Map.Entry<String, String[]> entry : params.entrySet()) {
            String key = entry.getKey();
            String[] values = entry.getValue();
            if (key == null || key.isEmpty() || values == null || values.length == 0) {
                continue;
            }
            if (values.length == 1) {
                map.put(key, values[0]);
            } else {
                map.put(key, values);
            }
        }
        return map;
    }

    /**
     * 判断Map中是否存在指定的KEY
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 是否存在
     */
    public static boolean containsKey(Map<?, ?> map, String key) {
        if (map == null) {
            return false;
        }
        if (key == null || map.containsKey(key)) {
            return map.containsKey(key);
        } else if (isComplexKey(key)) {
            return ReflectTools.containsDepthFields(map, key);
        } else {
            return false;
        }
    }

    /**
     * 获取字符串类型的Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     */
    public static String getString(Map<?, ?> map, String key) {
        Object value = getValue(map, key);
        return value == null ? null : value.toString();
    }

    /**
     * 获取字符串数组的Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     */
    public static List<String> getStrings(Map<?, ?> map, String key) {
        Object value = getValue(map, key);
        if (value == null || "".equals(value)) {
            return new ArrayList<>();
        } else {
            return StringTools.splits(ConvertTools.parseList(value));
        }
    }

    /**
     * 获取Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return Map值
     */
    public static Object getValue(Map<?, ?> map, String key) {
        if (map == null) {
            return null;
        }
        if (key == null || map.containsKey(key)) {
            if (map instanceof ExpressionMap) {
                return ((ExpressionMap) map).getOriginal(key);
            } else {
                return map.get(key);
            }
        } else if (isComplexKey(key)) {
            return ReflectTools.getDepthValue(map, key);
        } else {
            return null;
        }
    }

    /**
     * 获取指定类型的Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值, 类型不匹配时返回null
     */
    public static <T> T getValue(Map<?, ?> map, String key, Class<T> clazz) {
        Object value = getValue(map, key);
        return convertValue(value, null, clazz);
    }

    private static <T> T convertValue(Object value, T defaults, Class<T> clazz) {
        if (value == null && defaults != null) {
            return defaults;
        } else {
            T result = JsonTools.convert(value, clazz);
            return result != null ? result : defaults;
        }
    }

    /**
     * 获取指定类型的Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param defaults 值不存在或值类型不匹配时返回的默认值
     * @param clazz 指定类型
     * @return Map值
     */
    public static <T> T getValue(Map<?, ?> map, String key, T defaults, Class<T> clazz) {
        Object value = getValue(map, key);
        return convertValue(value, defaults, clazz);
    }

    /**
     * 获取指定类型的Map值列表, 值不存在时将返回空List
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值列表, 值不存在将返回空List, 值类型不匹配时List项将返回null
     */
    public static <T> List<T> getList(Map<?, ?> map, String key, Class<T> clazz) {
        Object value = getValue(map, key);
        if (value == null) {
            return new ArrayList<>();
        }
        List<Object> list = ConvertTools.parseList(value);
        List<T> result = new ArrayList<>();
        for (Object item : list) {
            result.add(convertValue(item, null, clazz));
        }
        return result;
    }

    /**
     * 获取指定类型的Map值列表, 值不存在时将返回空List
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空列表
     * @param clazz 指定类型
     * @return Map值列表
     * @deprecated 改为 {@linkplain #getList(Map, String, Class)}
     */
    @Deprecated
    public static <T> List<T> getList(Map<?, ?> map, String key, boolean nullToEmpty, Class<T> clazz) {
        return getList(map, key, clazz);
    }

    /**
     * 获取子Map
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @return 子Map
     */
    public static Map<String, Object> getSubMap(Map<?, ?> map, String key) {
        Map<?, ?> value = getValue(map, key, Map.class);
        return toJsonMap(value);
    }

    /**
     * 获取子Map
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空Map
     * @return 子Map
     * @deprecated 改为 {@linkplain #getSubMap(Map, String)}
     */
    @Deprecated
    public static Map<String, Object> getSubMap(Map<?, ?> map, String key, boolean nullToEmpty) {
        return getSubMap(map, key);
    }

    /**
     * 获取子Map数组
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses
     * @return 子Map数组, 值不存在将返回空List, 值不能转换为Map时List项将返回null
     */
    public static List<Map<String, Object>> getSubMaps(Map<?, ?> map, String key) {
        Object value = getValue(map, key);
        if (value == null) {
            return new ArrayList<>();
        }
        return toJsonMaps(ConvertTools.parseList(value), false);
    }

    /**
     * 获取子Map数组
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空列表
     * @return 子Map数组
     * @deprecated 改为 {@linkplain #getSubMaps(Map, String)}
     */
    @Deprecated
    public static List<Map<String, Object>> getSubMaps(Map<?, ?> map, String key, boolean nullToEmpty) {
        return getSubMaps(map, key);
    }

    /**
     * 深度设置Map值<br>
     * a.b.c, a.b.c.d 不能共存, 保留路径最深的a.b.c.d
     *
     * <pre>
     * Map&lt;String, Object&gt; map = new HashMap&lt;&gt;();
     * MapTools.putValue(map, "author", "xxx"); // 该设置无效, 会被后面的覆盖掉
     * MapTools.putValue(map, "author.code", 100);
     * MapTools.putValue(map, "author.name", "zhaohuihua");
     *
     * MapTools.putValue(map, "code.folder.service", "service");
     * MapTools.putValue(map, "code.folder.page", "views");
     * MapTools.putValue(map, "code.folder", "java"); // 该设置会将上面两行覆盖掉
     * </pre>
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses
     * @param value 值
     */
    @SuppressWarnings("unchecked")
    public static Object putValue(Map<String, Object> map, String key, Object value) {
        if (key == null || key.indexOf('.') <= 0) {
            return map.put(key, value);
        }

        List<String> keys = StringTools.splits(key, '.');
        Iterator<String> iterator = keys.iterator();

        Map<String, Object> parent = map;
        while (parent != null && iterator.hasNext()) {
            String name = iterator.next();

            Object older = parent.get(name);
            if (iterator.hasNext()) {
                // 有下一级
                if (older instanceof Map) {
                    parent = (Map<String, Object>) older;
                } else {
                    // 如果之前有a.b.c, 新加一个a.b.c.d, 则用map覆盖掉a.b.c
                    Map<String, Object> newer = new HashMap<>();
                    parent.put(name, newer);
                    parent = newer;
                }
            } else {
                // 没有下一级
                return parent.put(name, value);
            }
        }
        return null;
    }

    /**
     * 删除map中的key
     *
     * @param map 原Map
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 被删除的对象
     */
    public static Object removeKey(Map<String, Object> map, String key) {
        if (key == null || key.indexOf('.') <= 0 || map.containsKey(key)) {
            return map.remove(key);
        }

        List<String> keys = StringTools.splits(key, '.');
        Iterator<String> iterator = keys.iterator();

        Map<?, ?> parent = map;
        while (iterator.hasNext()) {
            String name = iterator.next();

            Object older = parent.get(name);
            if (iterator.hasNext()) {
                // 有下一级
                if (older instanceof Map) {
                    parent = (Map<?, ?>) older;
                } else {
                    break;
                }
            } else {
                // 没有下一级
                return parent.remove(name);
            }
        }
        return null;
    }

    /**
     * 过滤数据字段<br>
     * <pre>
     * Map&lt;String, Object&gt; list = [ { main:{}, detail:{}, subject:{}, finance:[], target:[] } ];
     * String mainFields = "main:id,projectName,publishStatus";
     * String detailFields = "detail:id,totalAmount,holdingTime";
     * String subjectFields = "subject:id,customerName,industryCategory";
     * String financeFields = "finance:id,totalAssets,netAssets,netProfits,busiIncome";
     * String targetFields = "target:id,industryCategory,latestMkt,latestPer";
     * MapTools.filterFields(list, mainFields, detailFields, subjectFields, financeFields, targetFields);
     * </pre>
     *
     * @param list 过滤前的数据
     * @param fields 需要保留的字段列表
     * @return 过滤后的数据
     */
    public static List<Map<String, Object>> filterFields(List<Map<String, Object>> list, String... fields) {
        List<Map<String, Object>> results = new ArrayList<>();
        for (Map<String, Object> item : list) {
            results.add(filterFields(item, fields));
        }
        return results;
    }

    /**
     * 过滤数据字段<br>
     * <pre>
     * Map&lt;String, Object&gt; data = { main:{}, detail:{}, subject:{}, finance:[], target:[] };
     * String mainFields = "main:id,projectName,publishStatus";
     * String detailFields = "detail:id,totalAmount,holdingTime";
     * String subjectFields = "subject:id,customerName,industryCategory";
     * String financeFields = "finance:id,totalAssets,netAssets,netProfits,busiIncome";
     * String targetFields = "target:id,industryCategory,latestMkt,latestPer";
     * MapTools.filterFields(data, mainFields, detailFields, subjectFields, financeFields, targetFields);
     * </pre>
     *
     * @param data 过滤前的数据
     * @param fields 需要保留的字段列表
     * @return 过滤后的数据
     */
    public static Map<String, Object> filterFields(Map<String, Object> data, String... fields) {
        if (VerifyTools.isAnyBlank(data, fields)) {
            return data;
        }
        Map<String, Set<String>> conditions = parseCondition(fields);
        DepthMap result = new DepthMap();
        for (Map.Entry<String, Set<String>> entry : conditions.entrySet()) {
            String group = entry.getKey();
            Set<String> keys = entry.getValue();
            if (group == null) {
                fillToDepthMap(data, keys, result);
            } else {
                Object value = ReflectTools.getDepthValue(data, group);
                if (VerifyTools.isNotBlank(value)) {
                    fillToDepthMap(value, group, keys, result);
                }
            }
        }
        return result.map();
    }

    private static void fillToDepthMap(Map<String, Object> data, Set<String> keys, DepthMap container) {
        Map<String, Object> filtered = filterObject(data, keys);
        if (VerifyTools.isNotBlank(filtered)) {
            for (Map.Entry<String, Object> temp : filtered.entrySet()) {
                container.put(temp.getKey(), temp.getValue());
            }
        }
    }

    private static void fillToDepthMap(Object data, String group, Set<String> keys, DepthMap container) {
        if (data.getClass().isArray()) {
            List<?> list = ConvertTools.toList((Object[]) data);
            List<Map<String, Object>> filtered = filterCollection(list, keys);
            if (VerifyTools.isNotBlank(filtered)) {
                container.put(group, filtered);
            }
        } else if (data instanceof Collection) {
            List<Map<String, Object>> filtered = filterCollection((Collection<?>) data, keys);
            if (VerifyTools.isNotBlank(filtered)) {
                container.put(group, filtered);
            }
        } else {
            Map<String, Object> filtered = filterObject(data, keys);
            if (VerifyTools.isNotBlank(filtered)) {
                container.put(group, filtered);
            }
        }
    }

    private static Map<String, Object> filterObject(Object data, Set<String> keys) {
        DepthMap container = new DepthMap();
        for (String key : keys) {
            Object value = ReflectTools.getDepthValue(data, key);
            if (VerifyTools.isNotBlank(value)) {
                container.put(key, value);
            }
        }
        return container.map();
    }

    private static List<Map<String, Object>> filterCollection(Collection<?> data, Set<String> keys) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object object : data) {
            list.add(filterObject(object, keys));
        }
        return list;
    }

    private static Map<String, Set<String>> parseCondition(String... fields) {
        Map<String, Set<String>> conditions = new HashMap<>();
        for (String item : fields) {
            String[] array = StringTools.split(item, ';');
            for (String field : array) {
                String group = null;
                String keys = field;
                int index = field.indexOf(':');
                if (index == 0) {
                    keys = field.substring(index + 1).trim();
                } else if (index > 0) {
                    group = field.substring(0, index).trim();
                    keys = field.substring(index + 1).trim();
                }
                String[] fieldNames = StringTools.split(keys, true, ',');
                if (conditions.containsKey(group)) {
                    for (String i : fieldNames) {
                        if (VerifyTools.isNotBlank(i)) {
                            conditions.get(group).add(i);
                        }
                    }
                } else {
                    Set<String> list = new HashSet<>();
                    for (String i : fieldNames) {
                        if (VerifyTools.isNotBlank(i)) {
                            list.add(i);
                        }
                    }
                    conditions.put(group, list);
                }
            }
        }
        return conditions;
    }

    /** 树节点排序, 从顶级节点开始向下排列 **/
    public static List<Map<String, Object>> sortTreeNodes(List<Map<String, Object>> list, String codeField,
            String parentField) {
        // key=codeValue
        Map<Object, Map<String, Object>> idMaps = new IdentityHashMap<>();
        // key=codeValue, value=children
        Map<Object, List<Map<String, Object>>> childMaps = new IdentityHashMap<>();
        for (Map<String, Object> item : list) {
            Object codeValue = item.get(codeField);
            Object parentValue = item.get(parentField);
            idMaps.put(codeValue, item);
            if (VerifyTools.isBlank(parentValue)) {
                continue;
            }
            if (childMaps.containsKey(parentValue)) {
                childMaps.get(parentValue).add(item);
            } else {
                List<Map<String, Object>> temp = ConvertTools.toList(item);
                childMaps.put(parentValue, temp);
            }
        }
        // 先查找最顶层
        List<Map<String, Object>> temp = new ArrayList<>();
        for (Map<String, Object> item : list) {
            Object parentValue = item.get(parentField);
            if (!idMaps.containsKey(parentValue)) {
                temp.add(item);
            }
        }
        Map<Object, ?> codeValues = new IdentityHashMap<>();
        List<Map<String, Object>> sorted = new ArrayList<>();
        // 逐层向下查找子节点
        while (!temp.isEmpty()) {
            List<Map<String, Object>> children = new ArrayList<>();
            for (Map<String, Object> item : temp) {
                Object codeValue = item.get(codeField);
                if (codeValues.containsKey(codeValue)) {
                    continue; // 防止死循环
                }
                codeValues.put(codeValue, null);
                sorted.add(item);
                if (childMaps.containsKey(codeValue)) {
                    children.addAll(childMaps.get(codeValue));
                }
            }
            temp = children;
        }
        return sorted;
    }

    protected static boolean isComplexKey(String key) {
        return key.indexOf('.') > 0 || key.indexOf('|') > 0 || key.indexOf('[') > 0 && key.indexOf(']') > 0;
    }

    /**
     * 深度遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param map 根Map对象
     * @param interceptor 拦截处理器
     */
    public static void each(Map<String, Object> map, EachInterceptor interceptor) {
        doEachMap(null, map, interceptor);
    }

    /**
     * 深层遍历Map内容 (注意: 此方法会改变map的内容, 如对象变成Map,数组变成List)
     *
     * @param list 根Map对象数组
     * @param interceptor 拦截处理器
     */
    public static void each(List<?> list, EachInterceptor interceptor) {
        doEachList(null, list, interceptor);
    }

    private static boolean doEachMap(String parentPath, Map<String, Object> map, EachInterceptor interceptor) {
        for (Map.Entry<String, Object> item : map.entrySet()) {
            if (item.getKey() == null || item.getKey().trim().isEmpty()) {
                continue;
            }
            String fieldName = item.getKey();
            String fieldPath = StringTools.concat('.', parentPath, fieldName);
            Object fieldValue = item.getValue();
            MapEachEntry entry = new MapEachEntry(map, fieldPath, fieldName, fieldValue);
            // 调用拦截函数
            interceptor.intercept(entry);
            if (entry.isSkipAll()) {
                // 跳过全部
                return false;
            }
            if (entry.isSkipAfter()) {
                // 跳过当前容器中的后续字段
                break;
            }
            if (!entry.isSkipEnter() && entry.getValue() != null) {
                // 递归进入字段内部
                boolean isContinue = doEnterEntryValue(entry, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean doEachList(String parentPath, List<?> list, EachInterceptor interceptor) {
        for (int i = 0; i < list.size(); i++) {
            String childName = "[" + i + "]";
            String childPath = ReflectTools.concatFieldPaths(parentPath, childName);
            Object childValue = list.get(i);
            ListEachEntry entry = new ListEachEntry(list, childPath, childName, i, childValue);
            // 调用拦截函数
            interceptor.intercept(entry);
            if (entry.isSkipAll()) {
                // 跳过全部
                return false;
            }
            if (entry.isSkipAfter()) {
                // 跳过当前容器中的后续字段
                break;
            }
            if (!entry.isSkipEnter() && entry.getValue() != null) {
                boolean isContinue = doEnterEntryValue(entry, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean doEnterEntryValue(EachEntry entry, EachInterceptor interceptor) {
        String fieldPath = entry.getKey();
        Object fieldValue = entry.getValue();
        List<Object> list = ConvertTools.parseList(fieldValue);
        if (list.size() == 1 && list.get(0) == fieldValue) {
            // 不是数组
            if (fieldValue instanceof Map) {
                Map<String, Object> child = MapTools.toJsonMap((Map<?, ?>) fieldValue);
                boolean isContinue = doEachMap(fieldPath, child, interceptor);
                if (!isContinue) {
                    return false;
                }
            } else if (!ReflectTools.isPrimitive(fieldValue.getClass(), false)) {
                // 将Java对象转换为Map对象, 需要覆盖设置到容器中去
                Map<String, Object> child = JsonTools.beanToMap(fieldValue, true, false);
                if (entry instanceof EntryItem.Resetable) {
                    ((EntryItem.Resetable) entry).resetValue(child);
                }
                boolean isContinue = doEachMap(fieldPath, child, interceptor);
                if (!isContinue) {
                    return false;
                }
            }
        } else {
            // 遍历过程中ConvertTools.parseList改变了fieldValue结构
            // 例如Collection对象会转换为List对象
            // 需要覆盖设置到容器中去, 否则对List内容的修改无法变量入参对象
            if (entry instanceof EntryItem.Resetable) {
                ((EntryItem.Resetable) entry).resetValue(list);
            }
            // 遍历list内容
            boolean isContinue = doEachList(fieldPath, list, interceptor);
            if (!isContinue) {
                return false;
            }
        }
        return true;
    }

    /** 深度比较两个对象是否相等 **/
    public static boolean isDeepEquals(Object a, Object b) {
        DeepEqualsAssertion assertion = new DeepEqualsAssertion();
        assertion.assertDeepEquals(a, b, "Root");
        return assertion.getErrors().isEmpty();
    }

    /**
     * 使用指定的字段名对比查找对象在列表中的位置
     *
     * @param object 对象
     * @param list 列表
     * @param fieldNames 指定的字段名 (可为空,如果fieldNames为空或对比双方都不存在fieldNames则对比全部字段)
     * @return 返回所在位置, 从0开始, 未找到返回-1
     */
    public static int findInList(Object object, List<?> list, List<String> fieldNames) {
        if (!VerifyTools.isPlainObject(object)) {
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
                if (isMapFieldEquals(amap, bmap, fieldNames)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static boolean isMapFieldEquals(Map<String, Object> amap, Map<String, Object> bmap, List<String> keys) {
        if (VerifyTools.isBlank(keys)) {
            return isDeepEquals(amap, bmap);
        }
        String firstKey = keys.get(0);
        if (VerifyTools.isAllBlank(amap.get(firstKey), bmap.get(firstKey))) {
            // a/b对象都没有首字段, 则按全字段对比
            return isDeepEquals(amap, bmap);
        }
        for (String key : keys) {
            Object av = amap.get(key);
            Object bv = bmap.get(key);
            if (!isDeepEquals(av, bv)) {
                return false;
            }
        }
        return true;
    }

    /** 遍历Map的拦截处理器 **/
    public interface EachInterceptor {

        /**
         * 拦截处理方法
         *
         * @param entry 当前值
         */
        void intercept(EachEntry entry);
    }

    /**
     * 数组合并方式<br>
     *
     * @author zhaohuihua
     * @version 20240302
     * @since 5.6.240302
     */
    public enum MergeMode {
        /** 交织合并, a/b数组, 以b为准, a的元素向其中插入; q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,w,s,x,e,r,t,y,u,d,c **/
        AUTO,
        /** 向后追加, b追加到a的后面, 相同的元素合并到b在所在的位置; q,w,e,r,t,y,u + w,s,x,e,t,d,c = q,r,y,u,w,s,x,e,t,d,c **/
        APPEND,
        /** 向前追加, b追加到a的前面, 相同的元素合并到b在所在的位置; q,w,e,r,t,y,u + w,s,x,e,t,d,c = w,s,x,e,t,d,c,q,r,y,u **/
        PREPEND,
        /** 覆盖, a/b数组, 只要存在b就取b数组 **/
        OVERRIDE;

        /** 根据字符串转换为枚举值 **/
        public static MergeMode of(String mode) {
            for (MergeMode item : MergeMode.values()) {
                if (item.name().equalsIgnoreCase(mode)) {
                    return item;
                }
            }
            return null;
        }
    }

    private static final String MERGE_OPTION_FIELD = "$merge$";

    /**
     * 数组合并选项<br>
     * $merge$: { mode:'append', keys:'type+code', orderBy:'sortIndex asc, createTime desc' }<br>
     *
     * @author zhaohuihua
     * @version 20240302
     * @since 5.6.240302
     */
    public static class MergeOptions implements Copyable {

        /** 列表的合并方式, 支持auto/append/prepend/override **/
        private MergeMode listMergeMode;
        /** 列表中对象的唯一性识别字段列表 **/
        private List<String> listItemKeys;
        /** 列表中对象的排序方式 **/
        private Orderings listOrderBy;
        /** 选项字段名 (可为空, 如果为空则不允许从数据中获取选项) **/
        private String optionField;
        /** 强制覆盖为空值的特殊值 (可为空) **/
        private List<String> forceNullValues;
        /** 忽略字段匹配规则 **/
        private StringMatcher ignoreFieldMatcher;

        /**
         * 生成用于配置项合并的实例<br>
         * optionField="$merge$"<br>
         * forceNullValues="NULL","null"
         *
         * @return 实例
         */
        public static MergeOptions newConfigInstance() {
            return new MergeOptions().setOptionFieldDefaults().setForceNullDefaults();
        }

        /** 构造函数 **/
        public MergeOptions() {
        }

        @Override
        public MergeOptions copy() {
            MergeOptions instance = new MergeOptions();
            this.copyTo(instance);
            return instance;
        }

        /** 将当前对象的属性复制给目标对象 **/
        protected void copyTo(MergeOptions target) {
            target.listMergeMode = this.listMergeMode;
            target.listItemKeys = ConvertTools.deepCopyObject(this.listItemKeys);
            target.listOrderBy = this.listOrderBy;
            target.optionField = this.optionField;
            target.forceNullValues = ConvertTools.deepCopyObject(this.forceNullValues);
            target.ignoreFieldMatcher = this.ignoreFieldMatcher;
        }

        /** 判断是不是合并选项 **/
        public boolean isMergeOptions(Object object) {
            return object instanceof Map && ((Map<?, ?>) object).containsKey(optionField);
        }

        /** 获取列表的合并方式 **/
        public MergeMode getListMergeMode() {
            return listMergeMode;
        }

        /** 设置列表的合并方式 **/
        public MergeOptions setListMergeMode(MergeMode listMergeMode) {
            this.listMergeMode = listMergeMode;
            return this;
        }

        /** 设置列表的合并方式 **/
        public MergeOptions setListMergeMode(String mode) {
            this.listMergeMode = MergeMode.of(mode);
            return this;
        }

        /** 获取列表中对象的唯一性识别字段列表 **/
        public List<String> getListItemKeys() {
            return listItemKeys;
        }

        /** 设置列表中对象的唯一性识别字段列表 **/
        public MergeOptions setListItemKeys(String... listItemKeys) {
            if (listItemKeys == null) {
                this.listItemKeys = null;
            } else {
                List<String> list = ConvertTools.toList(listItemKeys);
                this.setListItemKeys(list);
            }
            return this;
        }

        /** 设置列表中对象的唯一性识别字段列表 **/
        public MergeOptions setListItemKeys(List<String> listItemKeys) {
            if (VerifyTools.isNotBlank(listItemKeys) && VerifyTools.isAnyBlank(listItemKeys.toArray())) {
                throw new FormFieldException("keys", ResultCode.PARAMETER_IS_REQUIRED)
                        .setDetails("keys item must not be null.");
            }
            this.listItemKeys = listItemKeys;
            return this;
        }

        /** 增加列表中对象的唯一性识别字段列表 **/
        public MergeOptions addListItemKeys(String... keys) {
            if (VerifyTools.isBlank(keys)) {
                return this;
            }
            if (this.listItemKeys == null) {
                this.listItemKeys = new ArrayList<>();
            }
            this.listItemKeys.addAll(Arrays.asList(keys));
            return this;
        }

        /** 获取列表中对象的排序方式 **/
        public Orderings getListOrderBy() {
            return listOrderBy;
        }

        /** 设置列表中对象的排序方式 **/
        public MergeOptions setListOrderBy(Orderings listOrderBy) {
            this.listOrderBy = listOrderBy;
            return this;
        }

        /** 设置列表中对象的排序方式 **/
        public MergeOptions setOrderBy(String orderBy) {
            this.listOrderBy = Orderings.of(orderBy);
            return this;
        }

        /** 获取选项字段名 **/
        public String getOptionField() {
            return optionField;
        }

        /** 设置选项字段名 **/
        public MergeOptions setOptionField(String optionField) {
            this.optionField = optionField;
            return this;
        }

        /** 设置默认的选项字段名 **/
        public MergeOptions setOptionFieldDefaults() {
            this.optionField = MERGE_OPTION_FIELD;
            return this;
        }

        /** 获取强制覆盖为空值的特殊值 **/
        public List<String> getForceNullValues() {
            return forceNullValues;
        }

        /** 设置强制覆盖为空值的特殊值 **/
        public MergeOptions setForceNullValues(List<String> forceNullValues) {
            this.forceNullValues = forceNullValues;
            return this;
        }

        /** 增加强制覆盖为空值的特殊值 **/
        public MergeOptions addForceNullValues(String... forceNullValues) {
            if (VerifyTools.isBlank(forceNullValues)) {
                return this;
            }
            if (this.forceNullValues == null) {
                this.forceNullValues = new ArrayList<>();
            }
            this.forceNullValues.addAll(Arrays.asList(forceNullValues));
            return this;
        }

        /** 设置默认的强制覆盖为空值的特殊值 **/
        public MergeOptions setForceNullDefaults() {
            this.forceNullValues = new ArrayList<>(Arrays.asList("NULL", "null"));
            return this;
        }

        /** 判断是否为强制覆盖为空值的特殊值 **/
        public boolean isForceNullValue(Object value) {
            return forceNullValues != null && value != null && forceNullValues.contains(value.toString());
        }

        /** 获取忽略字段匹配规则 **/
        public StringMatcher getIgnoreFieldMatcher() {
            return ignoreFieldMatcher;
        }

        /** 设置忽略字段匹配规则 **/
        public void setIgnoreFieldMatcher(StringMatcher ignoreFieldMatcher) {
            this.ignoreFieldMatcher = ignoreFieldMatcher;
        }

        /** 根据字符串转换为合并选项对象 **/
        public MergeOptions create(String string) {
            MergeMode mode = MergeMode.of(string);
            if (mode != null) {
                return this.copy().setListMergeMode(mode);
            } else {
                return this.copy().setListItemKeys(StringTools.splits(string, '+'));
            }
        }

        /** 根据Map转换为合并选项对象 **/
        public MergeOptions create(Map<String, Object> map) {
            MergeOptions result = this.copy();
            if (MapTools.containsKey(map, "mode")) {
                result.setListMergeMode(MapTools.getString(map, "mode"));
            }
            if (MapTools.containsKey(map, "keys||key")) {
                result.setListItemKeys(StringTools.splits(MapTools.getString(map, "keys||key"), '+'));
            }
            if (MapTools.containsKey(map, "orderBy")) {
                result.setOrderBy(MapTools.getString(map, "orderBy"));
            }
            if (MapTools.containsKey(map, "optionField")) {
                result.setOptionField(MapTools.getString(map, "optionField"));
            }
            if (MapTools.containsKey(map, "nullValue||forceNullValue")) {
                result.setForceNullValues(MapTools.getStrings(map, "nullValue||forceNullValue"));
            }
            return result;
        }

        /**
         * 使用keys指定的字段名对比查找对象在列表中的位置<br>
         * 如果keys为空或对比双方都不存在keys则对比全部字段<br>
         *
         * @param object 对象
         * @param list 列表
         * @return 返回所在位置, 从0开始, 未找到返回-1
         */
        public int findInList(Object object, List<?> list) {
            return MapTools.findInList(object, list, this.listItemKeys);
        }


        /** 插入合并规则 **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        @SuppressWarnings("unchecked")
        public void insertMergeOptions(List<?> list, MergeMode mode, String key, String orderBy) {
            if (doFindMergeOptions(null, list, false) != null) {
                // 已存在, 不添加
                return;
            }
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
            options.put(this.optionField, merge);
            ((List<Object>) list).add(0, options);
        }

        /** 从数组中查找合并选项 (如果找不到就返回this) **/
        public MergeOptions findMergeOptions(String fieldPath, List<?> a, List<?> b) {
            MergeOptions options = doFindMergeOptions(fieldPath, a, b, false);
            return options != null ? options : this;
        }

        /** 从数组中查找合并选项 (如果找不到就返回null; 子类可改写以实现根据fieldPath返回不同的对象) **/
        protected MergeOptions doFindMergeOptions(String fieldPath, List<?> a, List<?> b, boolean clear) {
            if (VerifyTools.isBlank(optionField)) {
                return null;
            }
            MergeOptions options = doFindMergeOptions(fieldPath, b, clear);
            if (options == null) {
                options = doFindMergeOptions(fieldPath, a, clear);
            }
            return options;
        }

        /** 从map中查找合并选项 (如果找不到就返回this) **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        public MergeOptions findMergeOptions(String fieldPath, List<?> list) {
            MergeOptions options = doFindMergeOptions(fieldPath, list, false);
            return options != null ? options : this;
        }

        /** 从map中清除合并选项 (如果找不到就返回null) **/
        // 合并方式, mode支持auto/append/prepend/override
        // $merge$: { mode:'append', key:'type+code', orderBy:'sortIndex asc, createTime desc' }
        public MergeOptions clearMergeOptions(String fieldPath, List<?> list) {
            return doFindMergeOptions(fieldPath, list, true);
        }

        protected MergeOptions doFindMergeOptions(String fieldPath, List<?> list, boolean clear) {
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
                return this.create((String) options);
            } else if (options instanceof Map) {
                return this.create(MapTools.toJsonMap((Map<?, ?>) options));
            } else {
                return null;
            }
        }

        /** 决定新的字段值 (提供外部介入途径) **/
        public Object resolveNewValue(String fieldPath, Object newer) {
            return resolveNewValue(fieldPath, null, newer);
        }

        /** 决定旧的字段值 (提供外部介入途径) **/
        public Object resolveOldValue(String fieldPath, Object older) {
            return resolveOldValue(fieldPath, older, null);
        }

        /** 决定新的字段值 (提供外部介入途径) **/
        public <T> Object resolveNewValue(String fieldPath, T older, T newer) {
            return ConvertTools.tryCopyObject(newer);
        }

        /** 决定旧的字段值 (提供外部介入途径) **/
        public <T> Object resolveOldValue(String fieldPath, T older, T newer) {
            return ConvertTools.tryCopyObject(older);
        }
    }
}
