package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeSet;
import com.gitee.qdbp.able.beans.Copyable;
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
        } else if (object instanceof Map && isListLikeness((Map<?, ?>) object)) {
            return new ArrayList<>(((Map<?, ?>) object).values());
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

    // 所有key是从0开始的连续整数, 就判定为类似数组
    // Yaml的数组有时会解析为key为序号的map, 因此加一个特殊处理
    private static boolean isListLikeness(Map<?, ?> map) {
        if (map.isEmpty() || !(map instanceof LinkedHashMap)) {
            return false;
        }
        int index = 0;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            if (key instanceof Integer) {
                if (key.equals(index++)) {
                    continue;
                }
            } else if (key instanceof String && StringTools.isDigit((String) key)) {
                if (Integer.parseInt((String) key) == index++) {
                    continue;
                }
            }
            return false;
        }
        // 所有key是从0开始的连续整数
        return true;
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
        return object == null ? null : String.valueOf(object);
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
     */
    public static Number toNumber(String value) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            throw new NumberFormatException("null");
        }
        Number number = toNumber(value, null);
        if (number == null) {
            throw new NumberFormatException(value);
        } else {
            return number;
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
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     * @since 4.1.0
     */
    public static Number toNumber(String value, Number defaults) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            return defaults;
        }
        value = value.trim();
        char firstChar = value.charAt(0);
        // 再怎么特殊的数字, 首字母也不外乎数字和点: 0x7FFFFFFF, 1.0E10, .001
        if ((firstChar < '0' || firstChar > '9') && firstChar != '.') {
            return defaults; // 首字母既不是数字也不是点, 应该就不是数字
        }
        if (value.contains(".") || value.contains("E") || value.contains("e")) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                return defaults;
            }
        } else {
            try {
                long n = Long.parseLong(value);
                if (n < Integer.MIN_VALUE || n > Integer.MAX_VALUE) {
                    return n;
                } else {
                    return (int) n;
                }
            } catch (NumberFormatException e) {
                return defaults;
            }
        }
    }

    /**
     * 转换为数字, 尽可能按照期望类型输出
     *
     * @param number 源数字
     * @param expect 期望类型
     * @param maxScale 最大的小数位
     * @return 数字
     */
    public static Number toNumber(BigDecimal number, Class<? extends Number> expect, int maxScale) {
        if (number == null) {
            return null;
        }
        BigDecimal value = clearTrailingZeros(number);
        if (value.scale() > maxScale) {
            value = value.setScale(maxScale, RoundingMode.HALF_UP);
            value = clearTrailingZeros(value);
        }
        if (expect == BigDecimal.class) {
            return value;
        }
        if (value.scale() == 0) {
            if (expect == BigInteger.class) {
                return value.toBigInteger();
            }
            if (expect == Integer.class || expect == int.class) {
                if (isWithinRange(value, Integer.MIN_VALUE, Integer.MAX_VALUE)) {
                    // 在Integer数值范围内, 返回intValue
                    return value.intValue();
                }
            } else if (expect == Long.class || expect == long.class) {
                if (isWithinRange(value, Long.MIN_VALUE, Long.MAX_VALUE)) {
                    // 在Long数值范围内, 返回longValue
                    return value.longValue();
                }
            } else if (expect == Double.class || expect == double.class) {
                if (isWithinRange(value, Double.MIN_VALUE, Double.MAX_VALUE)) {
                    // 在Double数值范围内, 返回doubleValue
                    return value.doubleValue();
                }
            } else if (expect == Float.class || expect == float.class) {
                if (isWithinRange(value, Float.MIN_VALUE, Float.MAX_VALUE)) {
                    // 在Float数值范围内, 返回floatValue
                    return value.floatValue();
                }
            } else if (expect == Byte.class || expect == byte.class) {
                if (isWithinRange(value, Byte.MIN_VALUE, Byte.MAX_VALUE)) {
                    // 在Byte数值范围内, 返回byteValue
                    return value.byteValue();
                }
            } else if (expect == Short.class || expect == short.class) {
                if (isWithinRange(value, Short.MIN_VALUE, Short.MAX_VALUE)) {
                    // 在Short数值范围内, 返回byteValue
                    return value.shortValue();
                }
            }
            if (isWithinRange(value, Integer.MIN_VALUE, Integer.MAX_VALUE)) {
                // 在Integer数值范围内, 返回intValue
                return value.intValue();
            } else if (isWithinRange(value, Long.MIN_VALUE, Long.MAX_VALUE)) {
                // 在Long数值范围内, 返回longValue
                return value.longValue();
            } else {
                // 超过Long的范围, 返回BigDecimal
                return value;
            }
        } else {
            if (expect == Double.class || expect == double.class) {
                if (isWithinRange(value, Double.MIN_VALUE, Double.MAX_VALUE)) {
                    // 在Double数值范围内, 返回doubleValue
                    return value.doubleValue();
                }
            } else if (expect == Float.class || expect == float.class) {
                if (isWithinRange(value, Float.MIN_VALUE, Float.MAX_VALUE)) {
                    // 在Float数值范围内, 返回floatValue
                    return value.floatValue();
                }
            }
            if (isWithinRange(value, Float.MIN_VALUE, Float.MAX_VALUE)) {
                // 在Float数值范围内, 返回floatValue
                return value.floatValue();
            } else if (isWithinRange(value, Double.MIN_VALUE, Double.MAX_VALUE)) {
                // 在Double数值范围内, 返回doubleValue
                return value.doubleValue();
            } else {
                // 超过Double的范围, 返回BigDecimal
                return value;
            }
        }
    }

    private static boolean isWithinRange(BigDecimal number, double min, double max) {
        return number.compareTo(BigDecimal.valueOf(min)) >= 0 && number.compareTo(BigDecimal.valueOf(max)) <= 0;
    }

    /**
     * 清除科学计数法
     *
     * @param number 目标数字
     * @return 最终结果
     */
    public static BigDecimal clearTrailingZeros(BigDecimal number) {
        number = number.stripTrailingZeros();
        // new BigDecimal(20000).stripTrailingZeros(); = 2E+4 (科学计数法)
        // 此时precision=1,scale=-4; 需要将scale设置为0
        if (number.scale() < 0) {
            number = number.setScale(0, RoundingMode.HALF_UP);
        }
        return number;
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     */
    public static int toInteger(String value) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            throw new NumberFormatException("null");
        }
        Long number = toLong(value, null);
        if (number == null) {
            throw new NumberFormatException(value);
        } else if (number > Integer.MAX_VALUE) {
            throw new NumberFormatException(value + " greater than Integer.MAX_VALUE");
        } else if (number < Integer.MIN_VALUE) {
            throw new NumberFormatException(value + " less than Integer.MIN_VALUE");
        } else {
            return number.intValue();
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     */
    public static Integer toInteger(String value, Integer defaults) {
        Long number = toLong(value, defaults == null ? null : Long.valueOf(defaults));
        if (number == null || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
            return defaults;
        } else {
            return number.intValue();
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     */
    public static long toLong(String value) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            throw new NumberFormatException("null");
        }
        Long number = toLong(value, null);
        if (number == null) {
            throw new NumberFormatException(value);
        } else {
            return number;
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     */
    public static Long toLong(String value, Long defaults) {
        if (VerifyTools.isBlank(value)) {
            return defaults;
        }

        value = value.trim();

        int flagIndex = value.indexOf('*');
        if (flagIndex == 0) {
            return defaults; // 格式错误
        }

        BigInteger number = null;
        if (flagIndex < 0) {
            try {
                number = parseBigInteger(value);
            } catch (NumberFormatException e) {
                return defaults;
            }
        } else {
            String[] values = StringTools.split(value, '*');
            for (String string : values) {
                if (string.isEmpty()) {
                    return defaults; // 格式错误
                }
                try {
                    if (number == null) {
                        number = parseBigInteger(string);
                    } else {
                        number = number.multiply(parseBigInteger(string));
                    }
                } catch (NumberFormatException e) {
                    return defaults; // 格式错误
                }
            }
        }

        if (number == null || number.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0
                || number.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
            return defaults;
        } else {
            return number.longValue();
        }
    }

    private static BigInteger parseBigInteger(String s) {
        if (StringTools.isNumber(s)) {
            return new BigInteger(s);
        } else if (StringTools.countCharacter(s, ':') == 2) {
            try {
                // 时间, 带毫秒或不带毫秒, 10:20:30, 10:5:8.360
                return BigInteger.valueOf(DateTools.parseTime(s));
            } catch (Exception e) {
                throw new NumberFormatException(s);
            }
        } else if (s.startsWith("P") || s.startsWith("p") || s.startsWith("-P") || s.startsWith("-p")) {
            try {
                // Duration since jdk8
                Class.forName("java.time.Duration");
            } catch (ClassNotFoundException e) {
                throw new NumberFormatException(s);
            }
            try {
                // P2DT3H4M / PT15H / PT15M
                return BigInteger.valueOf(java.time.Duration.parse(s).toMillis());
            } catch (Exception e) {
                throw new NumberFormatException(s);
            }
        } else {
            Long number = tryParseByteString(s);
            if (number == null) {
                throw new NumberFormatException(s);
            } else {
                return BigInteger.valueOf(number);
            }
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     */
    public static float toFloat(String value) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            throw new NumberFormatException("null");
        }
        Double number = toDouble(value, null);
        if (number == null) {
            throw new NumberFormatException(value);
        } else if (number > Float.MAX_VALUE) {
            throw new NumberFormatException(value + " greater than Float.MAX_VALUE");
        } else if (number < Float.MIN_VALUE) {
            throw new NumberFormatException(value + " less than Float.MIN_VALUE");
        } else {
            return number.floatValue();
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     */
    public static Float toFloat(String value, Float defaults) {
        Double number = toDouble(value, defaults == null ? null : Double.valueOf(defaults));
        if (number == null || number > Float.MAX_VALUE) {
            return defaults;
        } else {
            return number.floatValue();
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @return 数字
     * @throws NumberFormatException 数字格式错误
     */
    public static double toDouble(String value) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            throw new NumberFormatException("null");
        }
        Double number = toDouble(value, null);
        if (number == null) {
            throw new NumberFormatException(value);
        } else {
            return number;
        }
    }

    /**
     * 转换为数字
     *
     * @param value 源字符串, 支持乘法
     * @param defaults 默认值, 在表达式为空/表达式格式错误/表达式结果不是数字时返回默认值
     * @return 数字
     */
    public static Double toDouble(String value, Double defaults) throws NumberFormatException {
        if (VerifyTools.isBlank(value)) {
            return defaults;
        }

        value = value.trim();

        int flagIndex = value.indexOf('*');
        if (flagIndex == 0) {
            return defaults; // 格式错误
        }

        BigDecimal number = null;
        if (flagIndex < 0) {
            try {
                number = new BigDecimal(value);
            } catch (NumberFormatException e) {
                return defaults;
            }
        } else {
            String[] values = StringTools.split(value, '*');
            for (String string : values) {
                try {
                    if (number == null) {
                        number = new BigDecimal(string);
                    } else {
                        number = number.multiply(new BigDecimal(string));
                    }
                } catch (NumberFormatException e) {
                    return defaults;
                }
            }
        }

        if (number == null || number.compareTo(BigDecimal.valueOf(Double.MAX_VALUE)) > 0
                || number.compareTo(BigDecimal.valueOf(Double.MIN_VALUE)) < 0) {
            return defaults;
        } else {
            return number.doubleValue();
        }
    }

    /** 数字转换为BigDecimal **/
    public static BigDecimal toBigDecimal(Number number) {
        if (number == null) {
            return null;
        } else if (number instanceof BigDecimal) {
            return (BigDecimal) number;
        } else {
            return new BigDecimal(String.valueOf(number));
        }
    }

    /** BigDecimal转换为字符串 (清除小数点后末尾的0,不使用科学计数法) **/
    public static String toPlainString(BigDecimal number) {
        if (number == null) {
            return null;
        }
        return clearTrailingZeros(number).toPlainString();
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
     */
    public static String toDuration(Date begin, Date end) {
        return toDuration(begin, end, false);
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
     */
    public static String toDuration(Date begin, Date end, boolean useMillisecond) {
        return toDuration(end.getTime() - begin.getTime(), useMillisecond);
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
     */
    public static String toDuration(Date begin) {
        return toDuration(begin, false);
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
     */
    public static String toDuration(Date begin, boolean useMillisecond) {
        return toDuration(System.currentTimeMillis() - begin.getTime(), useMillisecond);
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
     */
    public static String toDuration(long time) {
        return toDuration(time, false);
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
     */
    public static String toDuration(long time, boolean useMillisecond) {
        long day = 24 * 60 * 60 * 1000;
        String pattern = useMillisecond ? "HH:mm:ss.SSS" : "HH:mm:ss";
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("GMT+0"));
        String string = fmt.format(new Date(time));
        if (time >= day) {
            string = (time / day) + "天" + string;
        }
        return string;
    }

    // KB/MB/GB/TB/PB/EB/ZB/YB
    // zebibyte/yobibyte已超出long范围
    private static final long kibibyte = 1024;
    private static final long mebibyte = kibibyte * kibibyte;
    private static final long gibibyte = mebibyte * kibibyte;
    private static final long tebibyte = gibibyte * kibibyte;
    private static final long pebibyte = tebibyte * kibibyte;
    private static final long exbibyte = pebibyte * kibibyte;
    private static final Map<String, Long> BYTE_UNITS = new LinkedHashMap<>();

    static { // 单位对应的倍数
        BYTE_UNITS.put("B", 1L);
        BYTE_UNITS.put("KB", kibibyte);
        BYTE_UNITS.put("MB", mebibyte);
        BYTE_UNITS.put("GB", gibibyte);
        BYTE_UNITS.put("TB", tebibyte);
        BYTE_UNITS.put("PB", pebibyte);
        BYTE_UNITS.put("EB", exbibyte);
        BYTE_UNITS.put("KiB".toUpperCase(), kibibyte);
        BYTE_UNITS.put("MiB".toUpperCase(), mebibyte);
        BYTE_UNITS.put("GiB".toUpperCase(), gibibyte);
        BYTE_UNITS.put("TiB".toUpperCase(), tebibyte);
        BYTE_UNITS.put("PiB".toUpperCase(), pebibyte);
        BYTE_UNITS.put("EiB".toUpperCase(), exbibyte);
    }

    /**
     * 转换为Byte描述字符串
     *
     * @param size B
     * @return B/KB/MB/GB/TB/PB/EB/ZB/YB
     */
    public static String toByteString(long size) {
        DecimalFormat df = new DecimalFormat("0.##");
        if (size < kibibyte) {
            return df.format(size) + "B";
        } else if (size < mebibyte) {
            return df.format(1.0 * size / kibibyte) + "KB";
        } else if (size < gibibyte) {
            return df.format(1.0 * size / mebibyte) + "MB";
        } else if (size < tebibyte) {
            return df.format(1.0 * size / gibibyte) + "GB";
        } else if (size < pebibyte) {
            return df.format(1.0 * size / tebibyte) + "TB";
        } else if (size < exbibyte) {
            return df.format(1.0 * size / pebibyte) + "PB";
        } else {
            return df.format(1.0 * size / exbibyte) + "EB";
        }
    }

    /**
     * 将Byte描述字符串转换字节数
     *
     * @param string B/KB/MB/GB/TB/PB/EB/ZB/YB
     * @return number of bytes
     */
    public static long parseByteString(String string) {
        VerifyTools.requireNotBlank(string, "ByteString");
        Long number = tryParseByteString(string);
        if (number == null) {
            throw new NumberFormatException(string);
        } else {
            return number;
        }
    }

    private static Long tryParseByteString(String string) {
        // 截取数字和单位
        String number = string.trim();
        String unit = null;
        char[] chars = number.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int p = chars.length - i;
            if (Character.isDigit(chars[p - 1])) {
                if (i > 0) {
                    number = string.substring(0, p);
                    unit = string.substring(p);
                }
                break;
            }
        }
        if (VerifyTools.isBlank(number)) {
            return null;
        }
        // 计算数值
        if (unit == null) {
            return Long.parseLong(number);
        } else {
            Long rate = BYTE_UNITS.get(unit.toUpperCase());
            if (rate == null) {
                return null;
            } else {
                return Long.parseLong(number) * rate;
            }
        }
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
                    return ConvertTools.toNumber(fieldValue);
                } catch (NumberFormatException ignore) {
                }
            }
        } else if (fieldName != null) {
            try {
                if (fieldName.endsWith("OfMinInDay") || fieldName.endsWith("OfMinDay")) {
                    Date date = DateTools.parse(fieldValue);
                    return DateTools.toStartTime(date);
                } else if (fieldName.endsWith("OfMaxInDay") || fieldName.endsWith("OfMaxDay")) {
                    Date date = DateTools.parse(fieldValue);
                    return DateTools.toEndTime(date);
                } else if (fieldName.endsWith("Date") || fieldName.endsWith("_DATE")) {
                    return DateTools.parse(fieldValue);
                } else if (fieldName.endsWith("Time") || fieldName.endsWith("_TIME")) {
                    return DateTools.parse(fieldValue);
                } else if (isLikeDateFormat(fieldValue)) {
                    return DateTools.parse(fieldValue);
                }
            } catch (IllegalArgumentException ignore) {
            }
        } else if (isLikeDateFormat(fieldValue)) {
            try {
                return DateTools.parse(fieldValue);
            } catch (IllegalArgumentException ignore) {
            }
        }

        return fieldValue;
    }

    /** 支持哪些日期格式 **/
    private static final List<String> DATE_FORMATS = Arrays.asList(
            "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm:ss.SSS"
    );

    private static boolean isLikeDateFormat(String source) {
        for (String format : DATE_FORMATS) {
            if (isDateFormatMatches(source, format)) {
                return true;
            }
        }
        return false;
    }

    // 检查字符串是不是日期时间格式
    private static boolean isDateFormatMatches(String source, String format) {
        if (VerifyTools.isAnyBlank(source, format)) {
            return false;
        }
        int sLength = source.length();
        int fLength = format.length();
        if (sLength != fLength) {
            return false;
        }
        for (int i = 0; i < fLength; i++) {
            char s = source.charAt(i);
            char c = format.charAt(i);
            if (c == 'y' || c == 'M' || c == 'd' || c == 'H' || c == 'h' || c == 'm' || c == 's' || c == 'S') {
                // 遇到yyyy MM dd HH mm ss SSS之类的字符, 则原字符必须是数字
                if (s < '0' || s > '9') {
                    return false;
                }
            } else {
                // 遇到其他字符, 则原字符必须与该字符相等
                if (s != c) {
                    return false;
                }
            }
        }
        return true;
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
     */
    public static <T> T deepCopyObject(T value) {
        T result = doDeepCopyObject(value);
        if (result != null && result == value) {
            if (value instanceof Copyable || ReflectTools.isPrimitive(value.getClass(), false)) {
                return result;
            } else {
                // 如果不是原生对象又没有实现Copyable接口, 就抛出异常
                throw new IllegalArgumentException("Cannot copy object that do not implement the 'Copyable' interface");
            }
        }
        return result;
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
