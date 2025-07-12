package com.gitee.qdbp.json;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * JsonService的基础实现类
 *
 * @author zhaohuihua
 * @version 20211207
 */
public abstract class JsonServiceForBase implements JsonService {

    protected final JsonFeature.Serialization serializationFeature;

    protected final JsonFeature.Deserialization deserializationFeature;

    public JsonServiceForBase() {
        this.serializationFeature = JsonInitializer.getGlobalSerializationFeature();
        this.deserializationFeature = JsonInitializer.getGlobalDeserializationFeature();
    }

    public JsonServiceForBase(JsonFeature.Serialization serializationFeature,
            JsonFeature.Deserialization deserializationFeature) {
        this.serializationFeature = serializationFeature.copy().lockToUnmodifiable();
        this.deserializationFeature = deserializationFeature.copy().lockToUnmodifiable();
    }

    @Override
    public <T> T parseAsObject(String jsonString, Type type) {
        return parseAsObject(jsonString, type, deserializationFeature);
    }

    @Override
    public <T> T parseAsObject(String jsonString, Class<T> clazz) {
        return parseAsObject(jsonString, clazz, deserializationFeature);
    }

    @Override
    public String toJsonString(Object object) {
        return toJsonString(object, serializationFeature);
    }

    @Override
    public Map<String, Object> parseAsMap(String jsonString) {
        return parseAsMap(jsonString, deserializationFeature);
    }

    @Override
    public <T> List<T> parseAsObjects(String jsonString, Class<T> clazz) {
        return parseAsObjects(jsonString, clazz, deserializationFeature);
    }

    @Override
    public List<Map<String, Object>> parseAsMaps(String jsonString) {
        return parseAsMaps(jsonString, deserializationFeature);
    }

    /**
     * 将Java对象转换为Map<br>
     * copy from fastjson JSON.toJSON(), 保留enum和date
     *
     * @param bean JavaBean对象
     * @return Map
     */
    @Override
    public Map<String, Object> beanToMap(Object bean) {
        if (bean == null) {
            return null;
        }
        return beanToMap(bean, true, false);
    }

    /**
     * 将Map数组转换为Java对象列表
     *
     * @param <T> 目标类型
     * @param maps Map数组
     * @param clazz 目标Java类
     * @return Java对象
     */
    @Override
    public <T, V> List<T> mapToBeans(Collection<Map<String, V>> maps, Class<T> clazz) {
        if (maps == null) {
            return null;
        }
        List<T> result = new ArrayList<>();
        for (Map<String, ?> map : maps) {
            result.add(mapToBean(map, clazz));
        }
        return result;
    }

    /**
     * 将Java对象转换为Map列表<br>
     * copy from fastjson JSON.toJSON(), 保留enum和date
     *
     * @param beans JavaBean对象列表
     * @return Map列表
     */
    @Override
    public List<Map<String, Object>> beanToMaps(Collection<?> beans) {
        return beanToMaps(beans, true, true);
    }

    /**
     * 将Java对象转换为Map列表
     *
     * @param beans Java对象
     * @param deep 是否递归转换子对象
     * @param clearBlankValue 是否清除空值
     * @return Map列表
     */
    @Override
    public List<Map<String, Object>> beanToMaps(Collection<?> beans, boolean deep, boolean clearBlankValue) {
        if (beans == null) {
            return null;
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object bean : beans) {
            result.add(beanToMap(bean, deep, clearBlankValue));
        }
        return result;
    }

    //\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    // 以下是低效率的默认实现方法, 如果对应的json框架有更高效的方法, 应重写
    ///////////////////////////////////////////////////////////////

    @Override
    public void mapFillToBean(Map<String, ?> map, Object bean) {
        if (map == null || map.isEmpty()) {
            return;
        }
        Class<?> type = bean.getClass();
        Object newer = mapToBean(map, type);
        Field[] fields = ReflectTools.getAllFields(type);
        for (Field field : fields) {
            if (map.containsKey(field.getName())) {
                try {
                    Object value = ReflectTools.getFieldValue(newer, field);
                    ReflectTools.setFieldValue(bean, field, value);
                } catch (Exception ignore) {
                }
            }
        }
    }

    @Override
    public <T> T mapToBean(Map<String, ?> map, Class<T> clazz) {
        if (map == null) {
            return null;
        }
        String string = toJsonString(map, serializationFeature);
        return parseAsObject(string, clazz, deserializationFeature);
    }

    @Override
    public Map<String, Object> beanToMap(Object bean, boolean deep, boolean clearBlankValue) {
        if (bean == null) {
            return null;
        }
        // TODO 需要保留enum和date, 需要实现deep=false的方法
        String string = toJsonString(bean, serializationFeature);
        Map<String, Object> map = parseAsMap(string, deserializationFeature);
        if (clearBlankValue) {
            MapTools.clearBlankValue(map);
        }
        return map;
    }
}
