package com.gitee.qdbp.tools.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.DepthMap;
import com.gitee.qdbp.able.beans.LinkedListMap;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.model.reusable.ExpressionMap;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.beans.MapPlus;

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
        if (map == null) {
            return;
        }
        Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<?, ?> entry = iterator.next();
            Object value = entry.getValue();
            if (VerifyTools.isBlank(value)) {
                iterator.remove();
            } else if (value instanceof Map) {
                clearBlankValue((Map<?, ?>) value);
            } else if (value instanceof Collection) {
                Collection<?> collection = (Collection<?>) value;
                for (Object item : collection) {
                    if (item instanceof Map) {
                        clearBlankValue((Map<?, ?>) item);
                    }
                }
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
        if (string == null || string.length() == 0) {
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
            if (key == null || key.length() == 0 || values == null || values.length == 0) {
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
     * 获取Map值
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return Map值
     */
    public static Object getValue(Map<?, ?> map, String key) {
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

    @SuppressWarnings("unchecked")
    private static <T> T convertValue(Object value, T defaults, Class<T> clazz) {
        if (value == null && defaults != null) {
            return defaults;
        } else {
            if (clazz == Map.class) {
                List<Object> objects = ConvertTools.parseList(value);
                if (objects.size() == 1 && objects.get(0) == value) {
                    // 如果列表容器只有value一个元素, 说明value不是列表
                    return (T) toJsonMap((Map<?, ?>) value);
                } else {
                    // 如果结果是数组, 包装成Map返回
                    return (T) new LinkedListMap(JsonTools.beanToMaps(objects, true, false));
                }
            } else {
                try {
                    T result = JsonTools.convert(value, clazz);
                    return result != null ? result : defaults;
                } catch (Exception e) {
                    return defaults;
                }
            }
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
        Map<Object, Map<String, Object>> idMaps = new HashMap<>();
        // key=codeValue, value=children
        Map<Object, List<Map<String, Object>>> childMaps = new HashMap<>();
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
        Map<Object, ?> codeValues = new HashMap<>();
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
    @SuppressWarnings("all")
    public static void each(List<Map<String, Object>> list, EachInterceptor interceptor) {
        // new ListEntry(list) jdk7语法检查报错
        List<Object> objects = new ArrayList<>();
        objects.addAll(list);
        ListEntry listEntry = new ListEntry(objects);
        for (int i = 0; i < list.size(); i++) {
            String childName = "[" + i + "]";
            Object childValue = list.get(i);
            listEntry.init(childName, childName, i, childValue);
            interceptor.intercept(listEntry);
            if (listEntry.enter && listEntry.fieldValue != null) {
                doEachHandleEntry(listEntry, interceptor);
            }
        }
    }

    private static void doEachMap(String parentPath, Map<String, Object> map, EachInterceptor interceptor) {
        MapEntry mapEntry = new MapEntry(map);
        for (Map.Entry<String, Object> item : map.entrySet()) {
            if (item.getKey() == null || item.getKey().trim().length() == 0) {
                continue;
            }
            String fieldName = item.getKey();
            String fieldPath = StringTools.concat('.', parentPath, fieldName);
            Object fieldValue = item.getValue();
            mapEntry.init(fieldPath, fieldName, fieldValue);
            interceptor.intercept(mapEntry);
            if (mapEntry.enter && mapEntry.fieldValue != null) {
                doEachHandleEntry(mapEntry, interceptor);
            }
        }
    }

    private static void doEachHandleEntry(FieldEntry mapEntry, EachInterceptor interceptor) {
        String fieldPath = mapEntry.getFieldPath();
        String fieldName = mapEntry.getFieldName();
        Object fieldValue = mapEntry.getFieldValue();
        List<Object> list = ConvertTools.parseList(fieldValue);
        if (list.size() == 1 && list.get(0) == fieldValue) {
            // 不是数组
            if (fieldValue instanceof Map) {
                Map<String, Object> child = MapTools.toJsonMap((Map<?, ?>) fieldValue);
                doEachMap(fieldPath, child, interceptor);
            } else if (!ReflectTools.isPrimitive(fieldValue.getClass(), false)) {
                Map<String, Object> child = JsonTools.beanToMap(fieldValue, true, false);
                mapEntry.setValue(child);
                doEachMap(fieldPath, child, interceptor);
            }
        } else {
            mapEntry.setValue(list);
            ListEntry listEntry = new ListEntry(list);
            for (int i = 0; i < list.size(); i++) {
                String suffix = "[" + i + "]";
                String childName = fieldName + suffix;
                String childPath = fieldPath + suffix;
                Object childValue = list.get(i);
                listEntry.init(childPath, childName, i, childValue);
                interceptor.intercept(listEntry);
                if (listEntry.enter && listEntry.fieldValue != null) {
                    doEachHandleEntry(listEntry, interceptor);
                }
            }
        }
    }

    /** 遍历Map的拦截处理器 **/
    public interface EachInterceptor {

        /**
         * 拦截处理方法
         *
         * @param entry 当前值
         */
        void intercept(FieldEntry entry);
    }

    /** 遍历Map的字段项变量 **/
    public interface FieldEntry {

        String getFieldPath();

        String getFieldName();

        Object getFieldValue();

        void setValue(Object value);

        /** 设置额外的参数 (如果父对象是数组, 则该操作无效) **/
        void putExtraValue(String key, Object value);

        /** 获取额外的参数 **/
        MapPlus getExtraValues();

        /** 是否已处理 (只要调用了setValue/putExtraValue就是已处理) **/
        boolean isHandled();

        /** 是否进入容器, 如果设置为false则不继续处理容器内容 (只在容器值时有效) **/
        void setEnter(boolean enter);
    }

    private static class MapEntry implements FieldEntry {

        private final Map<String, Object> map;
        private String fieldPath;
        private String fieldName;
        private Object fieldValue;
        private final MapPlus extras = new MapPlus();
        /** 是否已处理 (只要调用了setValue/putExtraValue就是已处理) **/
        private boolean handled;
        /** 是否进入容器, 如果设置为false则不继续处理容器内容 (只在容器值时有效) **/
        private boolean enter;

        private MapEntry(Map<String, Object> map) {
            this.map = map;
        }

        public void init(String fieldPath, String fieldName, Object fieldValue) {
            this.fieldPath = fieldPath;
            this.fieldName = fieldName;
            this.fieldValue = fieldValue;
            this.extras.clear();
            this.handled = false;
            this.enter = true;
        }

        @Override
        public String getFieldPath() {
            return fieldPath;
        }

        @Override
        public String getFieldName() {
            return fieldName;
        }

        @Override
        public Object getFieldValue() {
            return fieldValue;
        }

        @Override
        public void setValue(Object value) {
            this.map.put(this.fieldName, value);
            this.fieldValue = value;
            this.handled = true;
        }

        @Override
        public void putExtraValue(String key, Object value) {
            this.map.put(key, value);
            this.extras.put(key, value);
            this.handled = true;
        }

        @Override
        public MapPlus getExtraValues() {
            return new MapPlus(this.extras);
        }

        @Override
        public boolean isHandled() {
            return this.handled;
        }

        @Override
        public void setEnter(boolean enter) {
            this.enter = enter;
        }
    }

    private static class ListEntry implements FieldEntry {

        private final List<Object> list;
        private String fieldPath;
        private String fieldName;
        private int index;
        private Object fieldValue;
        /** 是否已处理 (只要调用了setValue/putExtraValue就是已处理) **/
        private boolean handled;
        /** 是否进入容器, 如果设置为false则不继续处理容器内容 (只在容器值时有效) **/
        private boolean enter;

        private ListEntry(List<Object> list) {
            this.list = list;
        }

        public void init(String fieldPath, String fieldName, int index, Object fieldValue) {
            this.fieldPath = fieldPath;
            this.fieldName = fieldName;
            this.index = index;
            this.fieldValue = fieldValue;
            this.handled = false;
            this.enter = true;
        }

        @Override
        public String getFieldPath() {
            return fieldPath;
        }

        @Override
        public String getFieldName() {
            return fieldName;
        }

        @Override
        public Object getFieldValue() {
            return fieldValue;
        }

        @Override
        public void setValue(Object value) {
            this.list.set(this.index, value);
            this.fieldValue = value;
            this.handled = true;
        }

        @Override
        public void putExtraValue(String key, Object value) {
            // 父对象是数组, 则该操作无效
        }

        @Override
        public MapPlus getExtraValues() {
            return null;
        }

        @Override
        public boolean isHandled() {
            return this.handled;
        }

        @Override
        public void setEnter(boolean enter) {
            this.enter = enter;
        }
    }
}
