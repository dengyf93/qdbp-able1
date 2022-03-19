package com.gitee.qdbp.tools.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.DepthMap;
import com.gitee.qdbp.able.model.reusable.ExpressionMap;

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
     * 清除Map中的空值
     * 
     * @param map Map对象
     */
    @SuppressWarnings("unchecked")
    public static void clearBlankValue(Map<String, Object> map) {
        if (map == null) {
            return;
        }
        Iterator<Map.Entry<String, Object>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            Object value = entry.getValue();
            if (VerifyTools.isBlank(value)) {
                iterator.remove();
            } else if (value instanceof Map) {
                clearBlankValue((Map<String, Object>) value);
            } else if (value instanceof Collection) {
                Collection<?> collection = (Collection<?>) value;
                for (Object item : collection) {
                    if (item instanceof Map) {
                        clearBlankValue((Map<String, Object>) item);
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
        if (string == null) {
            return null;
        }
        if (string.length() == 0) {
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
        } else if (key.indexOf('.') > 0 || key.indexOf('|') > 0 || key.indexOf('[') > 0 && key.indexOf(']') > 0) {
            return ReflectTools.containsDepthFields(map, key);
        } else {
            return false;
        }
    }

    /**
     * 获取字符串类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, ConvertTools.getString("xxx")将返回null
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     */
    public static String getString(Map<?, ?> map, String key) {
        Object value = getValue(map, key);
        return value instanceof String ? (String) value : null;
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
                return ((ExpressionMap)map).getOriginal(key);
            } else {
                return map.get(key);
            }
        } else if (key.indexOf('.') > 0 || key.indexOf('|') > 0 || key.indexOf('[') > 0 && key.indexOf(']') > 0) {
            return ReflectTools.getDepthValue(map, key);
        } else {
            return null;
        }
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100(Integer), ConvertTools.getValue("xxx", Double.class)将返回null
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值
     */
    @SuppressWarnings("unchecked")
    public static <T> T getValue(Map<?, ?> map, String key, Class<T> clazz) {
        Object value = getValue(map, key);
        return value != null && clazz.isAssignableFrom(value.getClass()) ? (T) value : null;
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100(Integer), ConvertTools.getValue("xxx", Double.class)将返回null
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param defaults 值不存在或值类型不匹配时返回的默认值
     * @param clazz 指定类型
     * @return Map值
     */
    @SuppressWarnings("unchecked")
    public static <T> T getValue(Map<?, ?> map, String key, T defaults, Class<T> clazz) {
        Object value = getValue(map, key);
        return value != null && clazz.isAssignableFrom(value.getClass()) ? (T) value : defaults;
    }

    /**
     * 获取指定类型的Map值列表<br>
     * 注意: 该方法不进行类型转换, 如果key指向的对象不是Iterable, 将返回null<br>
     * 注意: 如果Iterable中存在类型不匹配的元素, 也会返回null
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值列表, 值不存在或值类型不匹配时返回null
     */
    public static <T> List<T> getList(Map<?, ?> map, String key, Class<T> clazz) {
        return getList(map, key, false, clazz);
    }

    /**
     * 获取指定类型的Map值列表<br>
     * 注意: 该方法不进行类型转换, 如果key指向的对象不是Iterable且不是clazz对象, 将返回null或空列表<br>
     * 注意: 如果Iterable中存在类型不匹配的元素, 也会返回null或空列表
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空列表
     * @param clazz 指定类型
     * @return Map值列表
     */
    @SuppressWarnings("unchecked")
    public static <T> List<T> getList(Map<?, ?> map, String key, boolean nullToEmpty, Class<T> clazz) {
        Object value = getValue(map, key);
        if (value == null) {
            return nullToEmpty ? new ArrayList<T>() : null;
        } else if (!(value instanceof Iterable)) {
            if (clazz.isAssignableFrom(value.getClass())) {
                List<T> list = new ArrayList<>();
                list.add((T) value);
                return list;
            } else {
                return nullToEmpty ? new ArrayList<T>() : null;
            }
        }
        Iterable<?> collection = (Iterable<?>) value;
        List<T> list = new ArrayList<>();
        for (Object item : collection) {
            if (item == null) {
                list.add(null);
            } else if (clazz.isAssignableFrom(item.getClass())) {
                list.add((T) item);
            } else {
                return nullToEmpty ? new ArrayList<T>() : null; // 存在类型不匹配的元素, 返回空对象
            }
        }
        return list;
    }

    /**
     * 获取子Map
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @return 子Map
     */
    public static Map<String, Object> getSubMap(Map<?, ?> map, String key) {
        return getSubMap(map, key, false);
    }

    /**
     * 获取子Map
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0]
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空Map
     * @return 子Map
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> getSubMap(Map<?, ?> map, String key, boolean nullToEmpty) {
        Map<String, Object> result = getValue(map, key, Map.class);
        return result == null && nullToEmpty ? new HashMap<String, Object>() : result;
    }

    /**
     * 获取子Map数组
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses
     * @return 子Map数组
     */
    public static List<Map<String, Object>> getSubMaps(Map<?, ?> map, String key) {
        return getSubMaps(map, key, false);
    }

    /**
     * 获取子Map数组
     * 
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空列表
     * @return 子Map数组
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static List<Map<String, Object>> getSubMaps(Map<?, ?> map, String key, boolean nullToEmpty) {
        List<Map> maps = getList(map, key, nullToEmpty, Map.class);
        if (maps == null) {
            return null;
        }
        // Cannot cast from List<Map> to List<Map<String,Object>>
        // return (List<Map<String, Object>>) maps;
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map item : maps) {
            result.add(item);
        }
        return result;
    }

    /**
     * 过滤数据字段<br>
     * <pre>
        Map&lt;String, Object&gt; list = [ { main:{}, detail:{}, subject:{}, finance:[], target:[] } ];
        String mainFields = "main:id,projectName,publishStatus";
        String detailFields = "detail:id,totalAmount,holdingTime";
        String subjectFields = "subject:id,customerName,industryCategory";
        String financeFields = "finance:id,totalAssets,netAssets,netProfits,busiIncome";
        String targetFields = "target:id,industryCategory,latestMkt,latestPer";
        MapTools.filterFields(list, mainFields, detailFields, subjectFields, financeFields, targetFields);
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
        Map&lt;String, Object&gt; data = { main:{}, detail:{}, subject:{}, finance:[], target:[] };
        String mainFields = "main:id,projectName,publishStatus";
        String detailFields = "detail:id,totalAmount,holdingTime";
        String subjectFields = "subject:id,customerName,industryCategory";
        String financeFields = "finance:id,totalAssets,netAssets,netProfits,busiIncome";
        String targetFields = "target:id,industryCategory,latestMkt,latestPer";
        MapTools.filterFields(data, mainFields, detailFields, subjectFields, financeFields, targetFields);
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
        Map<String, Set<String>> conditions = parseConditioin(fields);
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

    private static Map<String, Set<String>> parseConditioin(String... fields) {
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
    public static List<Map<String, Object>> sortTreeNodes(List<Map<String, Object>> list, String codeField, String parentField) {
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
}
