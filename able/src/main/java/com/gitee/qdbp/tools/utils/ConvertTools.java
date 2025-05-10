package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.function.BaseFunction;
import com.gitee.qdbp.tools.beans.MapPlus;

/**
 * 格式转换工具
 *
 * @author zhaohuihua
 * @version 151221
 */
public class ConvertTools {

    /** 静态工具类私有构造方法 **/
    private ConvertTools() {
    }

    /**
     * 将对象解析为列表
     *
     * @param object 待解析的对象
     * @return 解析后的列表, 如果object=null将返回空列表
     * @since 4.1.0
     */
    public static List<Object> parseList(Object object) {
        if (object == null) {
            return new ArrayList<>();
        }
        if (object instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) object;
            return list;
        } else if (object instanceof Collection) {
            return new ArrayList<>((Collection<?>) object);
        } else if (object.getClass() == int[].class) {
            List<Object> list = new ArrayList<>();
            for (int item : (int[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == long[].class) {
            List<Object> list = new ArrayList<>();
            for (long item : (long[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == double[].class) {
            List<Object> list = new ArrayList<>();
            for (double item : (double[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == float[].class) {
            List<Object> list = new ArrayList<>();
            for (float item : (float[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == short[].class) {
            List<Object> list = new ArrayList<>();
            for (short item : (short[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == byte[].class) {
            List<Object> list = new ArrayList<>();
            for (byte item : (byte[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == char[].class) {
            List<Object> list = new ArrayList<>();
            for (char item : (char[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass() == boolean[].class) {
            List<Object> list = new ArrayList<>();
            for (boolean item : (boolean[]) object) {
                list.add(item);
            }
            return list;
        } else if (object.getClass().isArray()) {
            return new ArrayList<>(Arrays.asList((Object[]) object));
        } else if (object instanceof Iterable) {
            List<Object> values = new ArrayList<>();
            Iterable<?> iterable = (Iterable<?>) object;
            for (Object temp : iterable) {
                values.add(temp);
            }
            return values;
        } else if (object instanceof Iterator) {
            List<Object> values = new ArrayList<>();
            Iterator<?> iterator = (Iterator<?>) object;
            while (iterator.hasNext()) {
                values.add(iterator.next());
            }
            return values;
        } else if (object instanceof Enumeration) {
            List<Object> values = new ArrayList<>();
            Enumeration<?> enumeration = (Enumeration<?>) object;
            while (enumeration.hasMoreElements()) {
                values.add(enumeration.nextElement());
            }
            return values;
        } else {
            return new ArrayList<>(Collections.singletonList(object));
        }
    }

    /**
     * 将对象解析为列表
     *
     * @param object 待解析的对象
     * @return 解析后的列表, 如果object=null则返回空列表
     * @since 4.1.0
     * @deprecated 改为 {@linkplain #parseList(Object)}
     */
    @Deprecated
    public static List<Object> parseListIfNullToEmpty(Object object) {
        return parseList(object);
    }

    /**
     * List转数组
     *
     * @param list 待转换的List
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @param <C> List内容的类型
     * @return 转换后的数组, 如果list=null将返回T[0]
     */
    public static <T, C extends T> T[] toArray(Collection<C> list, Class<T> clazz) {
        int size = list == null ? 0 : list.size();
        @SuppressWarnings("unchecked")
        T[] copy = clazz == Object[].class ? (T[]) new Object[size] : (T[]) Array.newInstance(clazz, size);
        return size == 0 ? copy : list.toArray(copy);
    }

    /**
     * List转数组
     *
     * @param list 待转换的List
     * @param clazz 目标类型
     * @param <T> 目标类型
     * @param <C> List内容的类型
     * @return 转换后的数组, 如果list=null则返回T[0]
     * @deprecated 改为 {@linkplain #toArray(Collection, Class)}
     */
    @Deprecated
    public static <T, C extends T> T[] toArrayIfNullToEmpty(Collection<C> list, Class<T> clazz) {
        return toArray(list, clazz);
    }

    /**
     * 数组转List
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @return 转换后的List, 如果array=null将返回空List
     */
    @SafeVarargs
    @SuppressWarnings("all")
    public static <T, C extends T> List<T> toList(C... array) {
        if (array == null) {
            return new ArrayList<>();
        } else {
            List<T> temp = new ArrayList<>();
            for (C item : array) {
                temp.add(item);
            }
            return temp;
        }
    }

    /**
     * 数组转List
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @return 转换后的List, 如果array=null则返回空List
     * @deprecated 改为 {@linkplain #toList(Object...)}
     */
    @Deprecated
    @SafeVarargs
    public static <T, C extends T> List<T> toListIfNullToEmpty(C... array) {
        return toList(array);
    }

    /**
     * 数组转Set
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @return 转换后的Set, 如果array=null将返回空Set
     */
    @SafeVarargs
    @SuppressWarnings("all")
    public static <T, C extends T> Set<T> toSet(C... array) {
        if (array == null) {
            return new HashSet<>();
        } else {
            Set<T> temp = new LinkedHashSet<>();
            for (C item : array) {
                temp.add(item);
            }
            return temp;
        }
    }

    /**
     * 数组转Set
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @return 转换后的Set, 如果array=null则返回空Set
     * @deprecated 改为 {@linkplain #toSet(Object...)}
     */
    @Deprecated
    @SafeVarargs
    public static <T, C extends T> Set<T> toSetIfNullToEmpty(C... array) {
        return toSet(array);
    }

    /**
     * 将key转换为map<br>
     * Map&lt;String, ?&gt; maps = ConvertTools.toKeyMaps("a,b,c");
     *
     * @param keys KEY
     * @return Map
     */
    public static Map<String, ?> toKeyMaps(String... keys) {
        Map<String, ?> map = new LinkedHashMap<>();
        if (keys != null) {
            for (String item : keys) {
                String[] array = StringTools.split(item, ',');
                for (String key : array) {
                    map.put(key, null);
                }
            }
        }
        return map;
    }

    /**
     * 将key的字符转换为map<br>
     * Map&lt;Character, ?&gt; maps = ConvertTools.toKeyMaps("abc");
     *
     * @param strings KEY
     * @return Map
     */
    @SuppressWarnings("all")
    public static Map<Character, ?> toCharMaps(String... strings) {
        Map<Character, ?> map = new LinkedHashMap<>();
        if (strings != null) {
            for (String string : strings) {
                char[] chars = string.toCharArray();
                for (int i = 0, z = chars.length; i < z; i++) {
                    map.put(chars[i], null);
                }
            }
        }
        return map;
    }

    /**
     * 数组转Map: key=数组项, value=null<br>
     * List&lt;String&gt; list = Arrays.asList("a", "b", ...);<br>
     * Map&lt;String, ?&gt; maps = ConvertTools.toMap(list);
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @param <V> 值类型
     * @return 转换后的Map, 如果array=null将返回空Map
     */
    public static <T, C extends T, V> Map<T, V> toMap(Collection<C> array) {
        return toMap(array, null);
    }

    /**
     * 数组转Map: key=数组项, 所有key都会指向同一个value<br>
     * List&lt;String&gt; list = Arrays.asList("a", "b", ...);<br>
     * Map&lt;String, Boolean&gt; maps = ConvertTools.toMap(list, true);
     *
     * @param array 数组
     * @param value 值
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @param <V> 值类型
     * @return 转换后的Map, 如果array=null将返回空Map
     */
    @SuppressWarnings("unchecked")
    public static <T, C extends T, V> Map<T, V> toMap(Collection<C> array, V value) {
        if (array == null) {
            return new LinkedHashMap<>();
        } else {
            Map<C, V> map = new LinkedHashMap<>();
            for (C field : array) {
                map.put(field, value);
            }
            // JDK1.7必须强转, JDK1.8不需要
            return (Map<T, V>) map;
        }
    }

    /**
     * 数组转Map: key=数组项, value=null<br>
     * List&lt;String&gt; list = Arrays.asList("a", "b", ...);<br>
     * Map&lt;String, ?&gt; maps = ConvertTools.toMapIfNullToEmpty(list);
     *
     * @param array 数组
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @param <V> 值类型
     * @return 转换后的Map, 如果array=null则返回空Map
     * @deprecated 改为 {@linkplain #toMap(Collection)}
     */
    @Deprecated
    public static <T, C extends T, V> Map<T, V> toMapIfNullToEmpty(Collection<C> array) {
        return toMap(array, null);
    }

    /**
     * 数组转Map: key=数组项, 所有key都会指向同一个value<br>
     * List&lt;String&gt; list = Arrays.asList("a", "b", ...);<br>
     * Map&lt;String, Boolean&gt; maps = ConvertTools.toMapIfNullToEmpty(list, true);
     *
     * @param array 数组
     * @param value 值
     * @param <T> 目标类型
     * @param <C> 数组内容的类型
     * @param <V> 值类型
     * @return 转换后的Map, 如果array=null则返回空Map
     * @deprecated 改为 {@linkplain #toMap(Collection, Object)}
     */
    @Deprecated
    public static <T, C extends T, V> Map<T, V> toMapIfNullToEmpty(Collection<C> array, V value) {
        return toMap(array, value);
    }

    /**
     * 对象转换为字符串<br>
     * 与String.valueOf()的区别是如果对象为null则返回null
     *
     * @param object 对象
     * @return 字符串
     */
    public static String toString(Object object) {
        return object == null ? null : toString(object, null, false);
    }

    /**
     * 字段值转换为字符串
     *
     * @param object 对象
     * @param endJson 如果是复杂对象, 是否转换为json
     * @return 转换结果
     */
    public static String toString(Object object, boolean endJson) {
        return object == null ? null : toString(object, null, endJson);
    }

    /**
     * 字段值转换为字符串
     *
     * @param object 对象
     * @param nullValue 对象为空时的默认值
     * @param endJson 如果是复杂对象, 是否转换为json
     * @return 转换结果
     */
    public static String toString(Object object, String nullValue, boolean endJson) {
        BaseFunction<Object, String> ended = endJson ? ToJsonString.INSTANCE : ToSimpleString.INSTANCE;
        return object == null ? null : toString(object, nullValue, ended);
    }

    /**
     * 字段值转换为字符串
     *
     * @param object 对象
     * @param nullValue 对象为空时的默认值
     * @param ended 复杂对象的转换函数
     * @return 转换结果
     */
    public static String toString(Object object, String nullValue, BaseFunction<Object, String> ended) {
        if (object == null) {
            return nullValue;
        } else if (object instanceof String) {
            return (String) object;
        } else if (object instanceof Date) {
            return DateTools.toNormativeString((Date) object);
        } else if (object instanceof Number) {
            return NumberTools.toPlainString(new BigDecimal(object.toString()));
        } else if (ReflectTools.isPrimitive(object.getClass(), false)) {
            return object.toString();
        } else {
            return ended.apply(object);
        }
    }

    private static class ToSimpleString implements BaseFunction<Object, String> {

        private static final ToSimpleString INSTANCE = new ToSimpleString();

        @Override
        public String apply(Object object) {
            return object == null ? null : object.toString();
        }
    }

    private static class ToJsonString implements BaseFunction<Object, String> {

        private static final ToJsonString INSTANCE = new ToJsonString();

        @Override
        public String apply(Object object) {
            return object == null ? null : JsonTools.toJsonString(object);
        }
    }

    /**
     * 转换为数字, 自动识别数据类型<br>
     * 1 -- Integer<br>
     * 10000000000 -- Long<br>
     * 1.0 -- Double<br>
     * 10000000000.0 -- Double<br>
     * 1.0E10 -- Double<br>
     *
     * @param value 源字符串
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @since 4.1.0
     * @deprecated 改为 {@linkplain NumberTools#toNumber(String)}
     */
    @Deprecated
    public static Number toNumber(String value) throws NumberFormatException {
        return NumberTools.toNumber(value);
    }

    /**
     * 转换为数字, 自动识别数据类型<br>
     * 1 -- Integer<br>
     * 10000000000 -- Long<br>
     * 1.0 -- Double<br>
     * 10000000000.0 -- Double<br>
     * 1.0E10 -- Double<br>
     *
     * @param value 源字符串
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @since 4.1.0
     * @deprecated 改为 {@linkplain NumberTools#toNumber(String, Number)}
     */
    @Deprecated
    public static Number toNumber(String value, Number defaults) {
        return NumberTools.toNumber(value, defaults);
    }

    /**
     * 转换为数字, 尽可能按照期望类型输出
     *
     * @param number 源数字
     * @param expect 期望类型 (可为空)
     * @param maxScale 最大的小数位, -1表示不处理
     * @return 数字
     * @deprecated 改为 {@linkplain NumberTools#toNumber(BigDecimal, Class, int)}
     */
    @Deprecated
    public static Number toNumber(BigDecimal number, Class<? extends Number> expect, int maxScale) {
        return NumberTools.toNumber(number, expect, maxScale);
    }

    /**
     * 清除科学计数法
     *
     * @param number 目标数字
     * @return 最终结果
     * @deprecated 改为 {@linkplain NumberTools#clearTrailingZeros(BigDecimal)}
     */
    @Deprecated
    public static BigDecimal clearTrailingZeros(BigDecimal number) {
        return NumberTools.clearTrailingZeros(number);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @see NumberTools#toInteger(String)
     */
    public static int toInteger(String value) throws NumberFormatException {
        return NumberTools.toInteger(value);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @see NumberTools#toInteger(String, Integer)
     */
    public static Integer toInteger(String value, Integer defaults) {
        return NumberTools.toInteger(value, defaults);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @see NumberTools#toLong(String)
     */
    public static long toLong(String value) throws NumberFormatException {
        return NumberTools.toLong(value);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @see NumberTools#toLong(String, Long)
     */
    public static Long toLong(String value, Long defaults) {
        return NumberTools.toLong(value, defaults);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @see NumberTools#toFloat(String)
     */
    public static float toFloat(String value) throws NumberFormatException {
        return NumberTools.toFloat(value);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @see NumberTools#toFloat(String, Float)
     */
    public static Float toFloat(String value, Float defaults) {
        return NumberTools.toFloat(value, defaults);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @see NumberTools#toDouble(String)
     */
    public static double toDouble(String value) throws NumberFormatException {
        return NumberTools.toDouble(value);
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @see NumberTools#toDouble(String, Double)
     */
    public static Double toDouble(String value, Double defaults) throws NumberFormatException {
        return NumberTools.toDouble(value, defaults);
    }

    /**
     * 数字转换为BigDecimal<br>
     * 不能直接使用new BigDecimal(number)<br>
     * new BigDecimal(8.88); // 值为8.8800000000000007815970093361102044582366943359375
     *
     * @param number 源数字
     * @return BigDecimal数字
     * @deprecated 改为 {@linkplain NumberTools#toBigDecimal(Number)}
     */
    @Deprecated
    public static BigDecimal toBigDecimal(Number number) {
        return NumberTools.toBigDecimal(number);
    }

    /**
     * 数字转换为普通字符串 (避免使用科学计数法)<br>
     * String string = String.valueOf(88888888.88); // 值为8.888888888E7<br>
     * String string = ConvertTools.toPlainString(88888888.88); // 值为88888888.88
     *
     * @param number 源数字
     * @return 普通字符串
     * @deprecated 改为 {@linkplain NumberTools#toPlainString(Number)}
     */
    @Deprecated
    public static String toPlainString(Number number) {
        return NumberTools.toPlainString(number);
    }

    /**
     * 转换为Boolean
     *
     * @param value 源字符串
     * @return 解析结果
     * @throws IllegalArgumentException 格式错误
     */
    public static boolean toBoolean(String value) throws IllegalArgumentException {
        if (VerifyTools.isBlank(value)) {
            throw new IllegalArgumentException("null");
        }
        value = value.trim();
        Boolean b = StringTools.isPositive(value, null);
        if (b == null) {
            throw new IllegalArgumentException(value);
        } else {
            return b;
        }
    }

    /**
     * 转换为Boolean
     *
     * @param value 源字符串
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 解析结果
     */
    public static Boolean toBoolean(String value, Boolean defaults) {
        if (VerifyTools.isBlank(value)) {
            return defaults;
        }
        value = value.trim();
        return StringTools.isPositive(value, defaults);
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param begin 开始时间
     * @param end 结束时间
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(Date, Date)
     * @see DateTools#toDurationMillisString(Date, Date)
     * @see DateTools#toDurationChineseString(Date, Date)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(Date begin, Date end) {
        String string = DateTools.toDurationSecondString(begin, end);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param begin 开始时间
     * @param useMillisecond 是否需要显示毫秒数
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(Date, Date)
     * @see DateTools#toDurationMillisString(Date, Date)
     * @see DateTools#toDurationChineseString(Date, Date)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(Date begin, Date end, boolean useMillisecond) {
        long millis = end.getTime() - begin.getTime();
        String string = DateTools.toDurationLogString(millis, useMillisecond);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param begin 开始时间
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(Date)
     * @see DateTools#toDurationMillisString(Date)
     * @see DateTools#toDurationChineseString(Date)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(Date begin) {
        String string = DateTools.toDurationSecondString(begin);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param begin 开始时间
     * @param useMillisecond 是否需要显示毫秒数
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(Date)
     * @see DateTools#toDurationMillisString(Date)
     * @see DateTools#toDurationChineseString(Date)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(Date begin, boolean useMillisecond) {
        long millis = System.currentTimeMillis() - begin.getTime();
        String string = DateTools.toDurationLogString(millis, useMillisecond);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param time 持续时间
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(long)
     * @see DateTools#toDurationMillisString(long)
     * @see DateTools#toDurationChineseString(long)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(long time) {
        String string = DateTools.toDurationSecondString(time);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为持续时间字符串<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1天03:08:08<br>
     * 31536000000=365天00:00:00<br>
     *
     * @param time 持续时间
     * @param useMillisecond 是否需要显示毫秒数
     * @return 持续时间字符串
     * @see DateTools#toDurationSecondString(long)
     * @see DateTools#toDurationMillisString(long)
     * @see DateTools#toDurationChineseString(long)
     * @deprecated
     */
    @Deprecated
    public static String toDuration(long time, boolean useMillisecond) {
        String string = DateTools.toDurationLogString(time, useMillisecond);
        return StringTools.replace(string, "DAY ", "天");
    }

    /**
     * 转换为Byte描述字符串
     *
     * @param size B
     * @return B/KB/MB/GB/TB/PB/EB/ZB/YB
     * @see NumberTools#toByteString(long)
     */
    public static String toByteString(long size) {
        return NumberTools.toByteString(size);
    }

    /**
     * 将Byte描述字符串转换字节数
     *
     * @param string B/KB/MB/GB/TB/PB/EB/ZB/YB
     * @return number of bytes
     * @see NumberTools#parseByteString(String)
     */
    public static long parseByteString(String string) {
        return NumberTools.parseByteString(string);
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @return 合并后的字符串
     */
    public static String joinToString(Collection<?> list) {
        return joinToString(list, ',', false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @param separator 分隔符, 可为空
     * @return 合并后的字符串
     */
    public static String joinToString(Collection<?> list, String separator) {
        return joinToString(list, separator, false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @param separator 分隔符
     * @return 合并后的字符串
     * @since 4.1.0
     */
    public static String joinToString(Collection<?> list, char separator) {
        return joinToString(list, separator, false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @return 合并后的字符串
     */
    public static String joinToString(Object[] array) {
        return joinToString(array, ',', false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @param separator 分隔符, 可为空
     * @return 合并后的字符串
     */
    public static String joinToString(Object[] array, String separator) {
        return joinToString(array, separator, false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @param separator 分隔符
     * @return 合并后的字符串
     * @since 4.1.0
     */
    public static String joinToString(Object[] array, char separator) {
        return joinToString(array, separator, false);
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     */
    public static String joinToString(Collection<?> list, boolean wrap) {
        return joinToString(list, ',', wrap);
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @param separator 分隔符, 可为空
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     */
    public static String joinToString(Collection<?> list, String separator, boolean wrap) {
        if (list == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(list)) {
            for (Object tmp : list) {
                if (separator != null && buffer.length() > 0) {
                    buffer.append(separator);
                }
                buffer.append(tmp);
            }
        }
        if (wrap) {
            buffer.insert(0, '[');
            buffer.append(']');
        }
        return buffer.toString();
    }

    /**
     * 将数组合并为字符串
     *
     * @param list 数组
     * @param separator 分隔符
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     */
    public static String joinToString(Collection<?> list, char separator, boolean wrap) {
        if (list == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(list)) {
            for (Object tmp : list) {
                if (buffer.length() > 0) {
                    buffer.append(separator);
                }
                buffer.append(tmp);
            }
        }
        if (wrap) {
            buffer.insert(0, '[');
            buffer.append(']');
        }
        return buffer.toString();
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     */
    public static String joinToString(Object[] array, boolean wrap) {
        return joinToString(array, ',', wrap);
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @param separator 分隔符, 可为空
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     */
    public static String joinToString(Object[] array, String separator, boolean wrap) {
        if (array == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(array)) {
            for (Object tmp : array) {
                if (separator != null && buffer.length() > 0) {
                    buffer.append(separator);
                }
                buffer.append(tmp);
            }
        }
        if (wrap) {
            buffer.insert(0, '[');
            buffer.append(']');
        }
        return buffer.toString();
    }

    /**
     * 将数组合并为字符串
     *
     * @param array 数组
     * @param separator 分隔符
     * @param wrap 是否用括号包起来
     * @return 合并后的字符串
     * @since 4.1.0
     */
    public static String joinToString(Object[] array, char separator, boolean wrap) {
        if (array == null) {
            return null;
        }
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(array)) {
            for (Object tmp : array) {
                if (buffer.length() > 0) {
                    buffer.append(separator);
                }
                buffer.append(tmp);
            }
        }
        if (wrap) {
            buffer.insert(0, '[');
            buffer.append(']');
        }
        return buffer.toString();
    }

    /**
     * 解析基本数据类型的字段值
     *
     * @param fieldName 字段名
     * @param fieldValue 字段值
     * @return 新值
     */
    public static Object tryParsePrimitiveValue(String fieldName, String fieldValue) {
        fieldValue = StringTools.trim(fieldValue);
        if (VerifyTools.isBlank(fieldValue)) {
            return null;
        }
        if ("true".equals(fieldValue)) {
            return true;
        } else if ("false".equals(fieldValue)) {
            return false;
        }

        if (StringTools.isNumber(fieldValue)) {
            if ("0".equals(fieldValue) || fieldValue.startsWith("0.") || !fieldValue.startsWith("0")) {
                try {
                    return NumberTools.toNumber(fieldValue);
                } catch (NumberFormatException ignore) {
                }
            }
        } else if (fieldName != null) {
            try {
                if (fieldName.endsWith("OfMinWithDay") || fieldName.endsWith("OfMinDay")) {
                    Date date = DateTools.parse(fieldValue);
                    return DateTools.toStartTime(date);
                } else if (fieldName.endsWith("OfMaxWithDay") || fieldName.endsWith("OfMaxDay")) {
                    Date date = DateTools.parse(fieldValue);
                    return DateTools.toEndTime(date);
                } else if (fieldName.endsWith("Date") || fieldName.endsWith("_DATE")) {
                    return DateTools.parse(fieldValue);
                } else if (fieldName.endsWith("Time") || fieldName.endsWith("_TIME")) {
                    return DateTools.parse(fieldValue);
                }
            } catch (IllegalArgumentException ignore) {
            }
        }
        if (DateTools.isLikeDateFormat(fieldValue)) {
            try {
                return DateTools.parse(fieldValue);
            } catch (IllegalArgumentException ignore) {
            }
        }

        return fieldValue;
    }

    /**
     * 压缩列表, 保留指定数目
     *
     * @param list 列表
     * @param max 保留数目
     * @return 压缩后的列表
     * @author zhaohuihua
     */
    public static <T> List<T> compressList(List<T> list, int max) {
        int total = list.size();
        List<T> compressed = new ArrayList<>();
        if (total <= max) {
            compressed.addAll(list);
            // System.out.print(String.format("%32s", ""));
        } else {
            // 保留最后一个点(第一个点肯定是保留的, 最后一个点也强制保留)
            max--;
            total--;
            T last = list.get(total);

            // 如从500中取80个点, 去掉最后一个点, 还要取79个点
            // 隔几个点取一次, 6 = 499 / 79
            int interval = total / max; // 间隔
            // 总共取多少次, 84 = 499 / 6 + 1
            int times = total / interval + (total % interval == 0 ? 0 : 1);
            // 会多出多少个点, 5 = 84 - 79
            int diff = times - max;
            // 既然会多, 那么有一部分就不能按6个点取一次, 而要按7个点取一次
            // 那要取多少次才能减少掉5个点呢, 取最小公倍数
            // 就是210 = 5 * 6 * 7
            int end = diff * interval * (interval + 1);
            for (int i = 0; i < total; ) {
                compressed.add(list.get(i));
                i += interval;
                // 达到end之前多隔一个点取一个
                if (i < end) {
                    i++;
                }
            }
            compressed.add(last);
            // System.out.print(String.format("%8d%8d%8d%8d", space, times, diff, end));
        }
        return compressed;
    }

    /**
     * 生成迪卡尔积
     *
     * @param sources 原二维数组
     * @return 迪卡尔积数组
     */
    // http://blog.sina.com.cn/s/blog_a6ae0b3b0101624x.html
    public static <T> List<List<T>> toCartesianList(List<List<T>> sources) {
        // 计算出笛卡尔积行数
        int rows = sources.size() > 0 ? 1 : 0;
        for (Collection<T> data : sources) {
            rows *= data.size();
        }

        // 笛卡尔积索引记录
        int[] record = new int[sources.size()];

        List<List<T>> results = new ArrayList<>();
        // 产生笛卡尔积
        for (int i = 0; i < rows; i++) {
            List<T> row = new ArrayList<>();
            // 生成笛卡尔积的每组数据
            for (int index = 0; index < record.length; index++) {
                row.add(sources.get(index).get(record[index]));
            }

            results.add(row);
            toCartesianList(sources, record, sources.size() - 1);
        }
        return results;
    }

    private static <T> void toCartesianList(List<List<T>> source, int[] record, int level) {
        record[level] = record[level] + 1;

        if (record[level] >= source.get(level).size() && level > 0) {
            record[level] = 0;
            toCartesianList(source, record, level - 1);
        }
    }

    /**
     * 清除Map中的空值
     *
     * @param map Map对象
     * @deprecated move to {@link MapTools#clearBlankValue(Map)}
     */
    @Deprecated
    public static void clearBlankValue(Map<?, ?> map) {
        MapTools.clearBlankValue(map);
    }

    /**
     * 解析请求参数
     *
     * @param params 请求参数
     * @return Map
     * @deprecated move to {@link MapTools#parseRequestParams(String)}
     */
    @Deprecated
    public static Map<String, String> parseRequestParams(String params) {
        return MapTools.parseRequestParams(params, null);
    }

    /**
     * 解析请求参数
     *
     * @param params 请求参数
     * @param charset 字符编码: 如果不为空, 将对value执行URLDecoder.decode(value, charset)
     * @return Map
     * @deprecated move to {@link MapTools#parseRequestParams(String, String)}
     */
    @Deprecated
    public static Map<String, String> parseRequestParams(String params, String charset) {
        return MapTools.parseRequestParams(params, charset);
    }

    /**
     * 获取字符串类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, ConvertTools.getString("xxx")将返回null
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @return 字符串
     * @deprecated move to {@link MapTools#getString(Map, String)}
     */
    @Deprecated
    public static String getMapString(Map<String, Object> map, String key) {
        return MapTools.getString(map, key);
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, ConvertTools.getValue("xxx", Boolean.class)将返回null
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值
     * @deprecated move to {@link MapTools#getValue(Map, String, Class)}
     */
    @Deprecated
    public static <T> T getMapValue(Map<String, Object> map, String key, Class<T> clazz) {
        return MapTools.getValue(map, key, clazz);
    }

    /**
     * 获取指定类型的Map值<br>
     * 注意: 该方法不进行类型转换, 如果map中存在xxx=100, ConvertTools.getValue("xxx", Boolean.class)将返回null
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param defaults 值不存在或值类型不匹配时返回的默认值
     * @param clazz 指定类型
     * @return Map值
     * @deprecated move to {@link MapTools#getValue(Map, String, Object, Class)}
     */
    @Deprecated
    public static <T> T getMapValue(Map<String, Object> map, String key, T defaults, Class<T> clazz) {
        return MapTools.getValue(map, key, defaults, clazz);
    }

    /**
     * 获取指定类型的Map值列表<br>
     * 注意: 该方法不进行类型转换, 如果key指向的对象不是Iterable, 将返回null或空列表<br>
     * 注意: 如果Iterable中存在类型不匹配的元素, 也会返回null或空列表
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param clazz 指定类型
     * @return Map值列表
     * @deprecated move to {@link MapTools#getList(Map, String, Class)}
     */
    @Deprecated
    public static <T> List<T> getMapValues(Map<String, Object> map, String key, Class<T> clazz) {
        return MapTools.getList(map, key, false, clazz);
    }

    /**
     * 获取指定类型的Map值列表<br>
     * 注意: 该方法不进行类型转换, 如果key指向的对象不是Iterable, 将返回null或空列表<br>
     * 注意: 如果Iterable中存在类型不匹配的元素, 也会返回null或空列表
     *
     * @param map Map容器
     * @param key KEY, 支持多级, 如user.addresses[0].telphone
     * @param nullToEmpty 值不存在或值类型不匹配时是否返回空列表
     * @param clazz 指定类型
     * @return Map值列表
     * @deprecated move to {@link MapTools#getList(Map, String, boolean, Class)}
     */
    @Deprecated
    public static <T> List<T> getMapValues(Map<String, Object> map, String key, boolean nullToEmpty, Class<T> clazz) {
        return MapTools.getList(map, key, nullToEmpty, clazz);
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
     * ConvertTools.filterFields(list, mainFields, detailFields, subjectFields, financeFields, targetFields);
     * </pre>
     *
     * @param list 过滤前的数据
     * @param fields 需要保留的字段列表
     * @return 过滤后的数据
     * @deprecated move to {@link MapTools#filterFields(List, String...)}
     */
    @Deprecated
    public static List<Map<String, Object>> filterFields(List<Map<String, Object>> list, String... fields) {
        return MapTools.filterFields(list, fields);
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
     * ConvertTools.filterFields(data, mainFields, detailFields, subjectFields, financeFields, targetFields);
     * </pre>
     *
     * @param data 过滤前的数据
     * @param fields 需要保留的字段列表
     * @return 过滤后的数据
     * @deprecated move to {@link MapTools#filterFields(Map, String...)}
     */
    @Deprecated
    public static Map<String, Object> filterFields(Map<String, Object> data, String... fields) {
        return MapTools.filterFields(data, fields);
    }

    /** LocalDateTime转换为Date **/
    public static Date toDate(LocalDateTime source) {
        ZoneId zoneId = ZoneId.systemDefault();
        // Combines this date-time with a time-zone to create a ZonedDateTime.
        ZonedDateTime zdt = source.atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    /** LocalDate转换为Date **/
    public static Date toDate(LocalDate source) {
        ZoneId zoneId = ZoneId.systemDefault();
        // Combines this date-time with a time-zone to create a ZonedDateTime.
        ZonedDateTime zdt = source.atStartOfDay().atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    /** LocalTime转换为Date **/
    public static Date toDate(LocalTime source) {
        LocalDateTime localDateTime = LocalDateTime.of(LocalDate.now(), source);
        ZoneId zoneId = ZoneId.systemDefault();
        // Combines this date-time with a time-zone to create a ZonedDateTime.
        ZonedDateTime zdt = localDateTime.atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    /** Date转换为LocalDateTime **/
    public static LocalDateTime toLocalDateTime(Date source) {
        Instant instant = source.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /** Date转换为LocalDate **/
    public static LocalDate toLocalDate(Date source) {
        Instant instant = source.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.toLocalDate();
    }

    /** Date转换为LocalTime **/
    public static LocalTime toLocalTime(Date source) {
        Instant instant = source.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.toLocalTime();
    }

    /**
     * 深度复制对象
     *
     * @deprecated 修改方法名, 此方法名不能描述功能, 改为 {@linkplain #deepCopyObject(Object)}
     */
    @Deprecated
    public static <T> T copyObject(T value) {
        return deepCopyObject(value);
    }

    /**
     * 深度复制对象<br>
     * 调用Copyable的copy()方法进行复制<br>
     * List/Set/Map容器将会循环递归复制其中的内容<br>
     *
     * @param value 原对象
     * @return 复制后的对象
     * @throws IllegalArgumentException 如果value既不是原生对象也不是容器对象, 又没有实现Copyable接口, 将会抛出异常
     * @param <T> 对象类型
     * @see #tryCopyObject(Object)
     */
    public static <T> T deepCopyObject(T value) {
        T result = doDeepCopyObject(value);
        if (result != null && result == value) {
            if (value instanceof Copyable || ReflectTools.isPrimitive(value.getClass(), false)) {
                return result;
            } else {
                // 如果不是原生对象又没有实现Copyable接口, 就抛出异常
                // 因为调这个方法是期望复制一个对象, 但是无法复制, 就应该抛出异常
                // 如果不希望抛出异常, 可使用tryCopyObject(Object)方法
                throw new IllegalArgumentException("Cannot copy object that do not implement the 'Copyable' interface");
            }
        }
        return result;
    }

    /**
     * 深度复制对象<br>
     * 调用Copyable的copy()方法进行复制<br>
     * List/Set/Map容器将会循环递归复制其中的内容<br>
     * 与deepCopyObject的不同是, 这个方法不会抛出异常
     *
     * @param value 原对象
     * @return 复制后的对象
     * @param <T> 对象类型
     */
    public static <T> T tryCopyObject(T value) {
        return doDeepCopyObject(value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T doDeepCopyObject(T value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Copyable) {
            return (T) ((Copyable) value).copy();
        }
        if (value instanceof List) {
            List<?> older = (List<?>) value;
            List<Object> newer = new ArrayList<>();
            for (Object o : older) {
                newer.add(doDeepCopyObject(o));
            }
            return (T) newer;
        }
        if (value instanceof Set) {
            Set<Object> newer;
            if (value instanceof TreeSet) {
                newer = new TreeSet<>();
            } else if (value instanceof LinkedHashSet) {
                newer = new LinkedHashSet<>();
            } else {
                newer = new HashSet<>();
            }
            Set<?> older = (Set<?>) value;
            for (Object o : older) {
                newer.add(doDeepCopyObject(o));
            }
            return (T) newer;
        }
        if (value instanceof MapPlus) {
            MapPlus newer = new MapPlus();
            MapPlus older = (MapPlus) value;
            for (Map.Entry<String, Object> entry : older.entrySet()) {
                newer.put(entry.getKey(), doDeepCopyObject(entry.getValue()));
            }
            return (T) newer;
        }
        if (value instanceof Map) {
            Map<Object, Object> newer;
            if (value instanceof LinkedHashMap) {
                newer = new LinkedHashMap<>();
            } else {
                newer = new HashMap<>();
            }
            Map<?, ?> older = (Map<?, ?>) value;
            for (Map.Entry<?, ?> entry : older.entrySet()) {
                newer.put(entry.getKey(), doDeepCopyObject(entry.getValue()));
            }
            return (T) newer;
        }
        return value;
    }
}
