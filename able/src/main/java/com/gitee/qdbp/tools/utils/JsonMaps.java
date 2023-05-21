package com.gitee.qdbp.tools.utils;

import java.util.List;
import java.util.Map;

/**
 * Map工具类
 *
 * @author zhaohuihua
 * @version 20230126
 */
class JsonMaps extends JsonFactory {

    /**
     * 获取Map中的字符串值, 并转换为字符串
     *
     * @param map Map
     * @param key KEY
     * @return 字符串
     * @deprecated 改为 {@linkplain MapTools#getString(Map, String)}
     */
    @Deprecated
    public static String getMapString(Map<String, Object> map, String key) {
        return MapTools.getString(map, key);
    }

    /**
     * 获取Map中的值, 并转换为指定类型
     *
     * @param map Map
     * @param key KEY
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @return 指定类型的值
     * @deprecated 改为 {@linkplain MapTools#getValue(Map, String, Class)}
     */
    @Deprecated
    public static <T> T getMapValue(Map<String, Object> map, String key, Class<T> clazz) {
        return MapTools.getValue(map, key, clazz);
    }

    /**
     * 获取Map中的值, 并转换为指定类型
     *
     * @param map Map
     * @param key KEY
     * @param defaults 默认值
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @return 指定类型的值
     * @deprecated 改为 {@linkplain MapTools#getValue(Map, String, Object, Class)}
     */
    @Deprecated
    public static <T> T getMapValue(Map<String, Object> map, String key, T defaults, Class<T> clazz) {
        return MapTools.getValue(map, key, defaults, clazz);
    }

    /**
     * 获取Map中的列表值
     *
     * @param map Map
     * @param key KEY
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @return 列表
     * @deprecated 改为 {@linkplain MapTools#getList(Map, String, Class)}
     */
    @Deprecated
    public static <T> List<T> getMapValues(Map<String, Object> map, String key, Class<T> clazz) {
        return MapTools.getList(map, key, clazz);
    }

    /**
     * 获取Map中的列表值
     *
     * @param map 原Map
     * @param key KEY
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @return 列表
     * @deprecated 改为 {@linkplain MapTools#getList(Map, String, Class)}
     */
    @Deprecated
    public static <T> List<T> getMapValues(Map<String, Object> map, String key, boolean nullToEmpty, Class<T> clazz) {
        return MapTools.getList(map, key, clazz);
    }

    /**
     * 获取Map中的子Map
     *
     * @param map 原Map
     * @param key KEY
     * @return Map
     * @deprecated 改为 {@linkplain MapTools#getSubMap(Map, String)}
     */
    @Deprecated
    public static Map<String, Object> getMapSubMap(Map<String, Object> map, String key) {
        return MapTools.getSubMap(map, key);
    }

    /**
     * 获取Map中的子Map列表
     *
     * @param map 原Map
     * @param key KEY
     * @return Map列表
     * @deprecated 改为 {@linkplain MapTools#getSubMaps(Map, String)}
     */
    @Deprecated
    public static List<Map<String, Object>> getMapSubMaps(Map<String, Object> map, String key) {
        return MapTools.getSubMaps(map, key);
    }

}
