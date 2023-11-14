package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import com.gitee.qdbp.able.beans.LinkedListMap;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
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

    @SuppressWarnings("unchecked")
    public static <T> T convert(Object object, Type type) {
        return findDefaultJsonService().convert(object, type);
    }

    @SuppressWarnings("unchecked")
    public static <T> T convert(Object object, Class<T> clazz) {
        if (object == null) {
            return convertNullToPrimitive(clazz);
        }
        if (clazz.isAssignableFrom(object.getClass())) {
            return (T) object;
        }
        if (object instanceof Number) {
            return convertNumberValue((Number) object, clazz);
        }
        if (object instanceof String) {
            return convertStringValue((String) object, clazz);
        }
        if (clazz == Map.class) {
            return convertObjectToMap(object);
        }
        if (clazz == boolean.class || clazz == Boolean.class) {
            return (T) convertObjectToBoolean(object, clazz);
        }
        return findDefaultJsonService().convert(object, clazz);
    }

    @SuppressWarnings("unchecked")
    private static <T> T convertNullToPrimitive(Class<T> clazz) {
        if (clazz == boolean.class) {
            return (T) Boolean.FALSE;
        } else if (clazz == int.class) {
            return (T) Integer.valueOf(0);
        } else if (clazz == long.class) {
            return (T) Long.valueOf(0);
        } else if (clazz == double.class) {
            return (T) Double.valueOf(0);
        } else if (clazz == short.class) {
            return (T) Short.valueOf((short) 0);
        } else if (clazz == byte.class) {
            return (T) Byte.valueOf((byte) 0);
        } else if (clazz == float.class) {
            return (T) Float.valueOf(0);
        } else {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T convertNumberValue(Number number, Class<T> clazz) {
        if (clazz == int.class || clazz == Integer.class) {
            return (T) Integer.valueOf(number.intValue());
        } else if (clazz == long.class || clazz == Long.class) {
            return (T) Long.valueOf(number.longValue());
        } else if (clazz == double.class || clazz == Double.class) {
            return (T) Double.valueOf(number.doubleValue());
        } else if (clazz == short.class || clazz == Short.class) {
            return (T) Short.valueOf(number.shortValue());
        } else if (clazz == byte.class || clazz == Byte.class) {
            return (T) Byte.valueOf(number.byteValue());
        } else if (clazz == float.class || clazz == Float.class) {
            return (T) Float.valueOf(number.floatValue());
        } else if (clazz == BigDecimal.class) {
            return (T) new BigDecimal(String.valueOf(number));
        } else if (clazz == BigInteger.class) {
            return (T) new BigInteger(String.valueOf(number));
        } else if (clazz == AtomicInteger.class) {
            return (T) new AtomicInteger(number.intValue());
        } else if (clazz == AtomicLong.class) {
            return (T) new AtomicLong(number.longValue());
        } else {
            return findDefaultJsonService().convert(number, clazz);
        }
    }

    private static Boolean convertObjectToBoolean(Object object, Class<?> clazz) {
        if (object instanceof Boolean) {
            return ((Boolean) object);
        }
        if (object instanceof Number) {
            return ((Number) object).doubleValue() != 0;
        }
        if (object instanceof CharSequence || object instanceof Character) {
            String string = object.toString();
            Boolean result = StringTools.isPositive(string, null);
            if (result != null) {
                return result;
            }
            throw new ServiceException(ResultCode.DATA_CONVERT_ERROR)
                    .setDetails(StringTools.ellipsis(string, 30) + " can't convert to " + clazz.getSimpleName());
        }
        throw new ServiceException(ResultCode.DATA_CONVERT_ERROR)
                .setDetails(object.getClass().getSimpleName() + " can't convert to " + clazz.getSimpleName());
    }

    @SuppressWarnings("unchecked")
    private static <T> T convertStringValue(String string, Class<T> clazz) {
        if (clazz == Date.class) {
            return (T) DateTools.parse(string);
        }
        if (clazz == int.class || clazz == Integer.class) {
            return (T) Integer.valueOf(ConvertTools.toInteger(string));
        }
        if (clazz == long.class || clazz == Long.class) {
            return (T) Long.valueOf(ConvertTools.toLong(string));
        }
        if (clazz == double.class || clazz == Double.class) {
            return (T) Double.valueOf(ConvertTools.toDouble(string));
        }
        if (clazz == float.class || clazz == Float.class) {
            return (T) Float.valueOf(ConvertTools.toFloat(string));
        }
        if (clazz == boolean.class || clazz == Boolean.class) {
            return (T) Boolean.valueOf(ConvertTools.toBoolean(string));
        }
        if (clazz == byte.class || clazz == Byte.class) {
            return (T) Byte.valueOf(string);
        }
        if (clazz == short.class || clazz == Short.class) {
            return (T) Short.valueOf(string);
        }
        if (VerifyTools.isJsonObjectString(string)) {
            if (clazz == Map.class) {
                return (T) parseAsMap(string);
            }
            if (clazz == HashMap.class) {
                return (T) new HashMap<>(parseAsMap(string));
            }
            if (clazz == LinkedHashMap.class) {
                return (T) new LinkedHashMap<>(parseAsMap(string));
            }
            if (!ReflectTools.isPrimitive(clazz, false)
                    && !clazz.isArray() && !Collection.class.isAssignableFrom(clazz)) {
                Map<String, Object> map = parseAsMap(string);
                return mapToBean(map, clazz);
            }
        }
        return findDefaultJsonService().convert(string, clazz);
    }

    @SuppressWarnings("unchecked")
    private static <T> T convertObjectToMap(Object object) {
        if (object instanceof Map) {
            return (T) MapTools.toJsonMap((Map<?, ?>) object);
        } else if (VerifyTools.isPlainObject(object)) {
            return (T) beanToMap(object, true, false);
        } else if (VerifyTools.isCollection(object)) {
            // 如果结果是数组, 包装成Map返回
            List<Object> objects = ConvertTools.parseList(object);
            return (T) new LinkedListMap(beanToMaps(objects, true, false));
        } else {
            throw new ServiceException(ResultCode.DATA_CONVERT_ERROR)
                    .setDetails(object.getClass().getSimpleName() + " can't convert to Map");
        }
    }

    /** 对象转换为字符串 **/
    public static String toJsonString(Object object) {
        return findDefaultJsonService().toJsonString(object);
    }

    /** 对象转换为字符串 **/
    public static String toJsonString(Object object, JsonFeature.Serialization feature) {
        return findDefaultJsonService().toJsonString(object, feature);
    }

    private static final JsonFeature.Serialization SIMPLIFY_FEATURE = JsonFeature.serialization()
            .setQuoteFieldNames(false)
            .setWriteFieldNullValue(false)
            .setWriteMapNullValue(false)
            .lockToUnmodifiable();

    /** 转换为简化的字符串, json的key不会有引号, 可以稍微简化一下结构 **/
    // 目前与toLogString相同, 但以后toLogString有可能会更加简化 (因为log不用考虑反序列化)
    public static String toSimpleString(Object object) {
        return findDefaultJsonService().toJsonString(object, SIMPLIFY_FEATURE);
    }

    /** 转换为日志字符串, 有可能无法反序列化, json的key不会有引号, 可以稍微简化一下结构 **/
    public static String toLogString(Object object) {
        return findDefaultJsonService().toJsonString(object, SIMPLIFY_FEATURE);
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
    public static <T> T parseAsObject(String jsonString, Type type) {
        return findDefaultJsonService().parseAsObject(jsonString, type);
    }

    /** 解析Json字符串对象 **/
    public static <T> T parseAsObject(String jsonString, Type type, JsonFeature.Deserialization feature) {
        return findDefaultJsonService().parseAsObject(jsonString, type, feature);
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
    public static <T, V> List<T> mapToBeans(Collection<Map<String, V>> maps, Class<T> clazz) {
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
