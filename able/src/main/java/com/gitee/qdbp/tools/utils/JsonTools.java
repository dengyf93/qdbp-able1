package com.gitee.qdbp.tools.utils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.json.JsonFeature;

/**
 * Json工具类<br>
 * 必须引入qdbp-json.jar, 且必须有fastjson/jackson/gson三个json基础jar之一
 *
 * @author zhaohuihua
 * @version 180621
 */
public class JsonTools extends JsonMaps {

    /** 静态工具类私有构造方法 **/
    private JsonTools() {
    }

    public static <T> T convert(Object object, Class<T> clazz) {
        return findDefaultJsonService().convert(object, clazz);
    }

    /** 对象转换为字符串 **/
    public static String toJsonString(Object object) {
        return findDefaultJsonService().toJsonString(object);
    }

    /** 对象转换为字符串 **/
    public static String toJsonString(Object object, JsonFeature.Serialization feature) {
        return findDefaultJsonService().toJsonString(object, feature);
    }

    private static final JsonFeature.Serialization UNQUOTE_FIELD_NAME_FEATURE =
            JsonFeature.serialization().setQuoteFieldNames(false).lockToUnmodifiable();

    /** 转换为日志字符串, json的key不会有引号, 可以稍微简化一下结构 **/
    public static String toLogString(Object object) {
        return findDefaultJsonService().toJsonString(object, UNQUOTE_FIELD_NAME_FEATURE);
    }

    /** 解析Json字符串对象 **/
    public static Map<String, Object> parseAsMap(String jsonString) {
        return findDefaultJsonService().parseAsMap(jsonString);
    }

    /** 解析Json字符串对象 **/
    public static Map<String, Object> parseAsMap(String jsonString, JsonFeature.Deserialization feature) {
        return findDefaultJsonService().parseAsMap(jsonString, feature);
    }

    /** 解析Json字符串数组 **/
    public static List<Map<String, Object>> parseAsMaps(String jsonString) {
        return findDefaultJsonService().parseAsMaps(jsonString);
    }

    /** 解析Json字符串数组 **/
    public static List<Map<String, Object>> parseAsMaps(String jsonString, JsonFeature.Deserialization feature) {
        return findDefaultJsonService().parseAsMaps(jsonString, feature);
    }

    /** 解析Json字符串对象 **/
    public static <T> T parseAsObject(String jsonString, Class<T> clazz) {
        return findDefaultJsonService().parseAsObject(jsonString, clazz);
    }

    /** 解析Json字符串对象 **/
    public static <T> T parseAsObject(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        return findDefaultJsonService().parseAsObject(jsonString, clazz, feature);
    }

    /** 解析Json字符串数组 **/
    public static <T> List<T> parseAsObjects(String jsonString, Class<T> clazz) {
        return findDefaultJsonService().parseAsObjects(jsonString, clazz);
    }

    /** 解析Json字符串数组 **/
    public static <T> List<T> parseAsObjects(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature) {
        return findDefaultJsonService().parseAsObjects(jsonString, clazz, feature);
    }

    /**
     * 将Map内容设置到Java对象中
     *
     * @param map Map
     * @param bean 目标Java对象
     */
    public static void mapFillToBean(Map<String, ?> map, Object bean) {
        findDefaultJsonService().mapFillToBean(map, bean);
    }

    /**
     * 将Map转换为Java对象
     *
     * @param <T> 目标类型
     * @param map Map
     * @param clazz 目标Java类
     * @return Java对象
     */
    public static <T> T mapToBean(Map<String, ?> map, Class<T> clazz) {
        return findDefaultJsonService().mapToBean(map, clazz);
    }

    /**
     * 将Java对象转换为Map
     *
     * @param bean JavaBean对象
     * @return Map
     */
    public static Map<String, Object> beanToMap(Object bean) {
        return findDefaultJsonService().beanToMap(bean);
    }

    /**
     * 将Java对象转换为Map
     *
     * @param bean Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map
     */
    public static Map<String, Object> beanToMap(Object bean, boolean deep, boolean clearBlankValue) {
        return findDefaultJsonService().beanToMap(bean, deep, clearBlankValue);
    }

    /**
     * 将Map数组转换为Java对象列表
     *
     * @param <T> 目标类型
     * @param maps Map数组
     * @param clazz 目标Java类
     * @return Java对象
     */
    public static <T> List<T> mapToBeans(Collection<Map<String, ?>> maps, Class<T> clazz) {
        return findDefaultJsonService().mapToBeans(maps, clazz);
    }

    /**
     * 将Java对象转换为Map列表<br>
     * copy from fastjson JSON.toJSON(), 保留enum和date
     *
     * @param beans JavaBean对象列表
     * @return Map列表
     */
    public static List<Map<String, Object>> beanToMaps(Collection<?> beans) {
        return findDefaultJsonService().beanToMaps(beans);
    }

    /**
     * 将Java对象转换为Map列表
     *
     * @param beans Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map列表
     */
    public static List<Map<String, Object>> beanToMaps(Collection<?> beans, boolean deep, boolean clearBlankValue) {
        return findDefaultJsonService().beanToMaps(beans, deep, clearBlankValue);
    }

    /**
     * 将对象转换为以换行符分隔的日志文本<br>
     * 如 newlineLogs(params, operator) 返回 \n\t{paramsJson}\n\t{operatorJson}<br>
     *
     * @param objects 对象
     * @return 日志文本
     */
    public static String newlineLogs(Object... objects) {
        StringBuilder buffer = new StringBuilder();
        for (Object object : objects) {
            buffer.append("\n\t");
            if (object == null) {
                buffer.append("null");
            } else if (object instanceof String) {
                buffer.append(object);
            } else {
                buffer.append(object.getClass().getSimpleName()).append(": ");
                buffer.append(toLogString(object));
            }
        }
        return buffer.toString();
    }
}
