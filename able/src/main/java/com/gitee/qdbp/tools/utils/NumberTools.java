package com.gitee.qdbp.tools.utils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import com.gitee.qdbp.able.matches.RegexpStringReplacer;
import com.gitee.qdbp.able.matches.StringReplacer;

/**
 * 数字转换工具<br>
 * 有很多方法是5.6.20240316从ConvertTools中独立出来的
 *
 * @author zhaohuihua
 * @version 20240316
 * @since 5.6.20240316
 */
public class NumberTools {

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
     * @since 4.1.0
     */
    public static Number toNumber(String value, Number defaults) {
        if (VerifyTools.isBlank(value)) {
            return defaults;
        }
        value = value.trim();
        BigDecimal number;
        try {
            number = new BigDecimal(value);
        } catch (NumberFormatException e) {
            return defaults;
        }
        return toNumber(number, null, -1);
    }

    /**
     * 转换为数字, 尽可能按照期望类型输出
     *
     * @param number 原数字
     * @param expect 期望类型 (可为空)
     * @param maxScale 最大的小数位, -1表示不处理
     * @return 数字
     */
    public static Number toNumber(BigDecimal number, Class<? extends Number> expect, int maxScale) {
        if (number == null) {
            return null;
        }
        BigDecimal value = clearTrailingZeros(number);
        if (maxScale >= 0 && value.scale() > maxScale) {
            value = value.setScale(maxScale, RoundingMode.HALF_UP);
            value = clearTrailingZeros(value);
        }
        if (expect == BigDecimal.class) {
            return value;
        }
        if (value.scale() == 0) {
            if (expect == BigInteger.class) {
                return value.toBigInteger();
            } else if (expect == Integer.class || expect == int.class) {
                if (withinRange(value, Integer.MIN_VALUE, Integer.MAX_VALUE)) {
                    // 在Integer数值范围内, 返回intValue
                    return value.intValue();
                }
            } else if (expect == Long.class || expect == long.class) {
                if (withinRange(value, Long.MIN_VALUE, Long.MAX_VALUE)) {
                    // 在Long数值范围内, 返回longValue
                    return value.longValue();
                }
            } else if (expect == Double.class || expect == double.class) {
                if (withinDoubleRange(value)) {
                    // 在Double数值范围内, 返回doubleValue
                    return value.doubleValue();
                }
            } else if (expect == Float.class || expect == float.class) {
                if (withinFloatRange(value)) {
                    // 在Float数值范围内, 返回floatValue
                    return value.floatValue();
                }
            } else if (expect == Byte.class || expect == byte.class) {
                if (withinRange(value, Byte.MIN_VALUE, Byte.MAX_VALUE)) {
                    // 在Byte数值范围内, 返回byteValue
                    return value.byteValue();
                }
            } else if (expect == Short.class || expect == short.class) {
                if (withinRange(value, Short.MIN_VALUE, Short.MAX_VALUE)) {
                    // 在Short数值范围内, 返回byteValue
                    return value.shortValue();
                }
            }
            if (withinRange(value, Integer.MIN_VALUE, Integer.MAX_VALUE)) {
                // 在Integer数值范围内, 返回intValue
                return value.intValue();
            } else if (withinRange(value, Long.MIN_VALUE, Long.MAX_VALUE)) {
                // 在Long数值范围内, 返回longValue
                return value.longValue();
            } else {
                // 超过Long的范围, 返回BigDecimal
                return value;
            }
        } else {
            if (expect == Double.class || expect == double.class) {
                if (withinDoubleRange(value)) {
                    // 在Double数值范围内, 返回doubleValue
                    return value.doubleValue();
                }
            } else if (expect == Float.class || expect == float.class) {
                if (withinDoubleRange(value)) {
                    // 在Float数值范围内, 返回floatValue
                    return value.floatValue();
                }
            }
            if (withinDoubleRange(value)) {
                // 在Float数值范围内, 返回floatValue
                return value.floatValue();
            } else if (withinDoubleRange(value)) {
                // 在Double数值范围内, 返回doubleValue
                return value.doubleValue();
            } else {
                // 超过Double的范围, 返回BigDecimal
                return value;
            }
        }
    }

    /** 判断数字是否在指定范围内 **/
    private static boolean withinRange(BigDecimal number, long min, long max) {
        return number.compareTo(BigDecimal.valueOf(min)) >= 0 && number.compareTo(BigDecimal.valueOf(max)) <= 0;
    }

    /** 判断数字是否在double范围内 **/
    private static boolean withinDoubleRange(BigDecimal number) {
        // 如果转换为double之后与原值不符, 说明已经超出double的存储范围
        // 不能判断double的最小值, 因为Double.MIN_VALUE=4.9e-324, 是一个比0略大的数字!
        return number != null && number.compareTo(toBigDecimal(number.doubleValue())) == 0;
    }

    /** 判断数字是否在float范围内 **/
    private static boolean withinFloatRange(BigDecimal number) {
        // 如果转换为float之后与原值不符, 说明已经超出float的存储范围
        // 不能判断float的最小值, 因为Double.MIN_VALUE=1.4e-45, 是一个比0略大的数字!
        return number != null && number.compareTo(toBigDecimal(number.floatValue())) == 0;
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
        BigDecimal number = parseBigDecimal(value);
        if (number == null) {
            throw new NumberFormatException(value);
        } else if (withinFloatRange(number)) {
            return number.floatValue();
        } else {
            throw new NumberFormatException(value + " out of the float range");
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
        BigDecimal number = parseBigDecimal(value);
        return withinFloatRange(number) ? Float.valueOf(number.floatValue()) : defaults;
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
        BigDecimal number = parseBigDecimal(value);
        if (number == null) {
            throw new NumberFormatException(value);
        } else if (withinDoubleRange(number)) {
            return number.doubleValue();
        } else {
            throw new NumberFormatException(value + " out of the double range");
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
        BigDecimal number = parseBigDecimal(value);
        return withinDoubleRange(number) ? Double.valueOf(number.doubleValue()) : defaults;
    }

    private static BigDecimal parseBigDecimal(String value) {
        if (VerifyTools.isBlank(value)) {
            return null;
        }

        value = value.trim();

        int flagIndex = value.indexOf('*');
        if (flagIndex == 0) {
            return null; // 格式错误
        }

        if (flagIndex < 0) {
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                return null;
            }
        } else {
            // 解析带乘号的数字: 5 * 1024 * 1024
            BigDecimal number = null;
            String[] values = StringTools.split(value, '*');
            for (String string : values) {
                try {
                    if (number == null) {
                        number = new BigDecimal(string);
                    } else {
                        number = number.multiply(new BigDecimal(string));
                    }
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return number;
        }
    }

    /**
     * 数字转换为BigDecimal<br>
     * 不能直接使用new BigDecimal(number)<br>
     * new BigDecimal(8.88); // 值为8.8800000000000007815970093361102044582366943359375
     *
     * @param number 原数字
     * @return BigDecimal数字
     */
    public static BigDecimal toBigDecimal(Number number) {
        if (number == null) {
            return null;
        } else if (number instanceof BigDecimal) {
            return (BigDecimal) number;
        } else {
            return new BigDecimal(String.valueOf(number));
        }
    }

    /**
     * 数字转换为普通字符串 (避免使用科学计数法)<br>
     * String string = String.valueOf(88888888.88); // 值为8.888888888E7<br>
     * String string = ConvertTools.toPlainString(88888888.88); // 值为88888888.88
     *
     * @param number 原数字
     * @return 普通字符串
     */
    public static String toPlainString(Number number) {
        if (number == null) {
            return null;
        }
        BigDecimal decimal;
        if (number instanceof BigDecimal) {
            decimal = (BigDecimal) number;
        } else {
            // 不能直接使用new BigDecimal(number)
            // new BigDecimal(8.88); // 值为8.8800000000000007815970093361102044582366943359375
            decimal = new BigDecimal(number.toString());
        }
        return clearTrailingZeros(decimal).toPlainString();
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
     * 将数字按指定要求进行格式化转换
     *
     * @param number 原数字
     * @param formatInfo 格式信息
     * @return 字符串
     */
    public static String format(Number number, FormatInfo formatInfo) {
        if (number == null) {
            return null;
        }
        if (formatInfo == null) {
            return toPlainString(number);
        }
        BigDecimal target = new BigDecimal(number.toString());
        if (formatInfo.getRate() != null) {
            target = target.divide(toBigDecimal(formatInfo.getRate()), 18, RoundingMode.HALF_UP);
        }
        if (formatInfo.getScale() != null) {
            target = target.setScale(formatInfo.getScale(), RoundingMode.HALF_UP);
        }
        target = clearTrailingZeros(target);

        StringBuilder buffer = new StringBuilder(target.toString());
        if (VerifyTools.isNotBlank(formatInfo.getPrefix())) {
            buffer.insert(0, formatInfo.getPrefix());
        }
        if (VerifyTools.isNotBlank(formatInfo.getSuffix())) {
            buffer.append(formatInfo.getSuffix());
        }
        if (Boolean.TRUE.equals(formatInfo.getTenThousands())) {
            return addThousandthPlace(buffer.toString());
        } else if (Boolean.FALSE.equals(formatInfo.getThousands())) {
            return buffer.toString();
        } else {
            return addThousandthPlace(buffer.toString());
        }
    }

    /**
     * 将字符串按指定要求转换为数字
     *
     * @param string 原字符串
     * @param formatInfo 格式信息
     * @return 数字
     */
    public static Number parse(String string, FormatInfo formatInfo) {
        if (string == null || string.length() == 0) {
            return null;
        }
        // 清除千分位和空格
        string = StringTools.removeChars(string, ',', ' ');
        if (formatInfo == null) {
            return toNumber(string);
        }
        // 清除前缀后缀
        if (formatInfo.getPrefix() != null) {
            string = StringTools.removePrefix(string, formatInfo.getPrefix());
        }
        if (formatInfo.getSuffix() != null) {
            string = StringTools.removeSuffix(string, formatInfo.getSuffix());
        }
        // 转换为数字
        BigDecimal target = clearTrailingZeros(new BigDecimal(string));
        // 校验最小最大值
        Number minValue = formatInfo.getMinValue();
        Number maxValue = formatInfo.getMaxValue();
        if (minValue != null && target.compareTo(toBigDecimal(minValue)) < 0) {
            throw new NumberFormatException(string + " less than min value [" + minValue + "]");
        }
        if (maxValue != null && target.compareTo(toBigDecimal(maxValue)) > 0) {
            throw new NumberFormatException(string + " greater than max value [" + maxValue + "]");
        }
        // 校验小数位数
        Integer scale = formatInfo.getScale();
        if (scale != null && target.scale() > scale) {
            if (Boolean.FALSE.equals(formatInfo.getRounding())) {
                throw new NumberFormatException(string + " scale greater than max scale [" + scale + "]");
            } else {
                target = target.setScale(scale, RoundingMode.HALF_UP);
            }
        }
        // 转换比例计算
        if (formatInfo.getRate() != null) {
            target = target.multiply(toBigDecimal(formatInfo.getRate()));
        }
        return toNumber(target, null, -1);
    }

    /** 千分位替换规则: 后面有3的倍数位数字的那个数字, 后面加逗号 **/
    private static final StringReplacer THOUSANDS = new RegexpStringReplacer("(\\d)(?=(?:\\d{3})+$)", "$1,");
    /** 万分位替换规则: 后面有4的倍数位数字的那个数字, 后面加空格 **/
    private static final StringReplacer TEN_THOUSANDS = new RegexpStringReplacer("(\\d)(?=(?:\\d{4})+$)", "$1 ");

    /**
     * 转换为千分位记数 (整数部分每3位加逗号)
     *
     * @param number 原数字
     * @return 新数字
     */
    public static String addThousandthPlace(Number number) {
        return addThousandthPlace(toPlainString(number), THOUSANDS);
    }

    /**
     * 转换为千分位记数 (整数部分每3位加逗号)
     *
     * @param number 原数字
     * @return 新数字
     */
    public static String addThousandthPlace(String number) {
        return addThousandthPlace(number, THOUSANDS);
    }

    /**
     * 转换为万分位记数 (整数部分每4位加空格)
     *
     * @param number 原数字
     * @return 新数字
     */
    public static String addTenThousandthPlace(Number number) {
        return addThousandthPlace(toPlainString(number), TEN_THOUSANDS);
    }

    /**
     * 转换为万分位记数 (整数部分每4位加空格)
     *
     * @param number 原数字
     * @return 新数字
     */
    public static String addTenThousandthPlace(String number) {
        return addThousandthPlace(number, TEN_THOUSANDS);
    }

    private static String addThousandthPlace(String number, StringReplacer replacer) {
        if (number == null || number.length() == 0) {
            return "";
        }
        int dotIndex = number.indexOf('.');
        String prefix;
        String suffix;
        if (dotIndex < 0) {
            prefix = number;
            suffix = "";
        } else {
            if (dotIndex < 4) {
                return number;
            }
            prefix = number.substring(0, dotIndex);
            suffix = number.substring(dotIndex);
        }
        // 后面有3的倍数位数字的那个数字, 后面加逗号
        return replacer.replace(prefix) + suffix;
    }

    /** 数字格式信息 **/
    public static class FormatInfo {

        /** 比率, 如比率为100, 则输入5时数据库保存500, 显示时还原为5; 如比率为0.01, 则输入5时保存0.05, 显示时还原为5 **/
        private Number rate;
        /** 小数位数 **/
        private Integer scale;
        /** 小数位数超长时是否四舍五入(仅用于parse方法), 如果设置为false则超长时报错, 默认为true **/
        private Boolean rounding;
        /** 前缀 **/
        private String prefix;
        /** 后缀 **/
        private String suffix;
        /** 最小值(仅用于parse方法)  **/
        private Number minValue;
        /** 最大值(仅用于parse方法)  **/
        private Number maxValue;
        /** 是否格式化为千分位记数 (每3位加逗号), 默认为true **/
        private Boolean thousands;
        /** 是否格式化为万分位记数 (每4位加空格), 默认为false **/
        private Boolean tenThousands;

        /** 比率, 如比率为100, 则输入5时数据库保存500, 显示时还原为5; 如比率为0.01, 则输入5时保存0.05, 显示时还原为5 **/
        public Number getRate() {
            return rate;
        }

        /** 比率, 如比率为100, 则输入5时数据库保存500, 显示时还原为5; 如比率为0.01, 则输入5时保存0.05, 显示时还原为5 **/
        public void setRate(Number rate) {
            this.rate = rate;
        }

        /** 小数位数 **/
        public Integer getScale() {
            return scale;
        }

        /** 小数位数 **/
        public void setScale(Integer scale) {
            this.scale = scale;
        }

        /** 小数位数超长时是否四舍五入(仅用于parse方法), 如果设置为false则超长时报错 **/
        public Boolean getRounding() {
            return rounding;
        }

        /** 小数位数超长时是否四舍五入(仅用于parse方法), 如果设置为false则超长时报错 **/
        public void setRounding(Boolean rounding) {
            this.rounding = rounding;
        }

        /** 最小值(仅用于parse方法)  **/
        public Number getMinValue() {
            return minValue;
        }

        /** 最小值(仅用于parse方法)  **/
        public void setMinValue(Number minValue) {
            this.minValue = minValue;
        }

        /** 最大值(仅用于parse方法)  **/
        public Number getMaxValue() {
            return maxValue;
        }

        /** 最大值(仅用于parse方法)  **/
        public void setMaxValue(Number maxValue) {
            this.maxValue = maxValue;
        }

        /** 前缀 **/
        public String getPrefix() {
            return prefix;
        }

        /** 前缀 **/
        public void setPrefix(String prefix) {
            this.prefix = prefix;
        }

        /** 后缀 **/
        public String getSuffix() {
            return suffix;
        }

        /** 后缀 **/
        public void setSuffix(String suffix) {
            this.suffix = suffix;
        }

        /** 是否格式化为千分位记数 (每3位加逗号) **/
        public Boolean getThousands() {
            return thousands;
        }

        /** 是否格式化为千分位记数 (整数部分每3位加逗号) **/
        public void setThousands(Boolean thousands) {
            this.thousands = thousands;
        }

        /** 是否格式化为万分位记数 (整数部分每4位加空格) **/
        public Boolean getTenThousands() {
            return tenThousands;
        }

        /** 是否格式化为万分位记数 (每4位加空格) **/
        public void setTenThousands(Boolean tenThousands) {
            this.tenThousands = tenThousands;
        }
    }
}
