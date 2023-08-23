package com.gitee.qdbp.json;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Json转换服务
 *
 * @author zhaohuihua
 * @version 20211207
 */
public interface JsonService {

    /** 数据类型转换 **/
    <T> T convert(Object object, Type type);

    /** 数据类型转换 **/
    <T> T convert(Object object, Class<T> clazz);

    /** 对象转换为Json字符串 **/
    String toJsonString(Object object);

    /** 对象转换为Json字符串 **/
    String toJsonString(Object object, JsonFeature.Serialization feature);

    /** 解析Json字符串对象 **/
    Map<String, Object> parseAsMap(String jsonString);

    /** 解析Json字符串对象 **/
    Map<String, Object> parseAsMap(String jsonString, JsonFeature.Deserialization feature);

    /** 解析Json字符串数组 **/
    List<Map<String, Object>> parseAsMaps(String jsonString);

    /** 解析Json字符串数组 **/
    List<Map<String, Object>> parseAsMaps(String jsonString, JsonFeature.Deserialization feature);

    /** 解析Json字符串对象 **/
    <T> T parseAsObject(String jsonString, Type type);

    /** 解析Json字符串对象 **/
    <T> T parseAsObject(String jsonString, Type type, JsonFeature.Deserialization feature);

    /** 解析Json字符串对象 **/
    <T> T parseAsObject(String jsonString, Class<T> clazz);

    /** 解析Json字符串对象 **/
    <T> T parseAsObject(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature);

    /** 解析Json字符串数组 **/
    <T> List<T> parseAsObjects(String jsonString, Class<T> clazz);

    /** 解析Json字符串数组 **/
    <T> List<T> parseAsObjects(String jsonString, Class<T> clazz, JsonFeature.Deserialization feature);

    /**
     * 将Map内容设置到Java对象中<br>
     * 遍历map中的key, 逐一设置到目标对象中
     *
     * @param map Map
     * @param bean 目标Java对象
     */
    void mapFillToBean(Map<String, ?> map, Object bean);

    /**
     * 将Map转换为Java对象
     *
     * @param <T> 目标类型
     * @param map Map
     * @param clazz 目标Java类
     * @return Java对象
     */
    <T> T mapToBean(Map<String, ?> map, Class<T> clazz);

    /**
     * 将Java对象转换为Map
     *
     * @param bean JavaBean对象
     * @return Map
     */
    Map<String, Object> beanToMap(Object bean);

    /**
     * 将Java对象转换为Map
     *
     * @param bean Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map
     */
    Map<String, Object> beanToMap(Object bean, boolean deep, boolean clearBlankValue);

    /**
     * 将Map数组转换为Java对象列表
     *
     * @param <T> 目标类型
     * @param maps Map数组
     * @param clazz 目标Java类
     * @return Java对象
     */
    <T, V> List<T> mapToBeans(Collection<Map<String, V>> maps, Class<T> clazz);

    /**
     * 将Java对象转换为Map列表<br>
     * copy from fastjson JSON.toJSON(), 保留enum和date
     *
     * @param beans JavaBean对象列表
     * @return Map列表
     */
    List<Map<String, Object>> beanToMaps(Collection<?> beans);

    /**
     * 将Java对象转换为Map列表
     *
     * @param beans Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map列表
     */
    List<Map<String, Object>> beanToMaps(Collection<?> beans, boolean deep, boolean clearBlankValue);
}
