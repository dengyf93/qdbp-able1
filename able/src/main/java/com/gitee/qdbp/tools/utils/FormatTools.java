package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.json.JsonFeature.Serialization;

/**
 * 格式化工具
 *
 * @author zhaohuihua
 * @version 20230330
 * @since 5.5.13
 */
public class FormatTools {

    /** 静态工具类私有构造方法 **/
    private FormatTools() {
    }

    /**
     * 格式化日期或数字, 如果不是日期也不是数字则返回null
     *
     * @param object 目标对象
     * @param pattern 格式
     * @return 转换后的字符或null
     */
    public static String formatValue(Object object, String pattern) {
        // pattern=yyyy年MM月dd日
        // pattern=#,###.00
        // 如果object是纯数字, 且pattern中既没有#也没有0, 就按时间戳处理
        if (object instanceof Long || object instanceof String && StringTools.isDigit((String) object)) {
            if (!pattern.contains("#") && !pattern.contains("0")) {
                long number = ConvertTools.toLong(object.toString());
                Date date = new Date(number);
                return DateTools.format(date, pattern);
            }
        }

        if (object instanceof Date) {
            // Date日期格式转换
            Date date = (Date) object;
            return DateTools.format(date, pattern);
        } else if (object instanceof TemporalAccessor) {
            // Jdk8日期格式转换
            TemporalAccessor date = (TemporalAccessor) object;
            return DateTimeFormatter.ofPattern(pattern).format(date);
        } else if (object instanceof Number) {
            return new DecimalFormat(pattern).format(object);
        } else if (object instanceof String) {
            String string = (String) object;
            if (StringTools.isNumber(string)) {
                Number number = NumberTools.toNumber(string);
                return new DecimalFormat(pattern).format(number);
            } else if (DateTools.isLikeDateFormat(string)) {
                try {
                    Date date = DateTools.parse(string);
                    return DateTools.format(date, pattern);
                } catch (Exception ignore) {
                    // ignore 解析失败不处理
                }
            }
        }
        return null;
    }

    /**
     * 格式化字符串, 支持json和xml的处理
     * @param string 源字符串
     * @return 格式化后的字符串
     * @since 5.5.14
     */
    public static String formatString(String string) {
        if (VerifyTools.isXmlString(string)) {
            return FormatTools.formatXml(string);
        } else if (VerifyTools.isJsonObjectString(string)) {
            Object object = JsonTools.parseAsMap(string);
            return formatJson(object);
        } else if (VerifyTools.isJsonArrayString(string)) {
            Object object = JsonTools.parseAsMaps(string);
            return formatJson(object);
        } else {
            return string;
        }
    }

    /**
     * 格式化Json字符串
     *
     * @param json 源字符串
     * @return 格式化后的字符串
     * @since 5.5.13
     */
    public static String formatJson(String json) {
        if (VerifyTools.isBlank(json)) {
            return json;
        }
        try {
            if (VerifyTools.isJsonObjectString(json)) {
                Object object = JsonTools.parseAsMap(json);
                return formatJson(object);
            } else if (VerifyTools.isJsonArrayString(json)) {
                Object object = JsonTools.parseAsMaps(json);
                return formatJson(object);
            } else {
                return json;
            }
        } catch (Exception ignore) {
            return json;
        }
    }

    /**
     * 格式化Json字符串
     *
     * @param object 源对象
     * @return 格式化后的字符串
     * @since 5.5.13
     */
    public static String formatJson(Object object) {
        Serialization serialization = JsonFeature.serialization()
                .setQuoteFieldNames(false)
                .setPrettyFormat(true)
                .lockToUnmodifiable();
        return JsonTools.toJsonString(object, serialization);
    }

    /**
     * 格式化XML字符串
     *
     * @param xml 源字符串
     * @return 格式化后的字符串
     * @since 5.5.13
     */
    public static String formatXml(String xml) {
        if (VerifyTools.isBlank(xml) || !VerifyTools.isXmlString(xml)) {
            return xml;
        }
        Reader reader = new StringReader(xml);
        try (StringWriter writer = new StringWriter()) {
            formatXml(reader, writer);
            return writer.getBuffer().toString();
        } catch (IOException e) {
            return xml;
        }
    }

    /**
     * 格式化XML字符串
     *
     * @param reader 输入
     * @param writer 输出
     * @since 5.5.13
     */
    public static void formatXml(Reader reader, Writer writer) throws IOException {
        int indent = 0;
        // <text>abcd</text> abcd是xxx标签中间的内容, 这里不能换行
        boolean ignoreIndent = false;
        boolean lastIsSpace = false;
        StringBuilder buffer = new StringBuilder();
        int index;
        while ((index = reader.read()) >= 0) {
            char c = (char) index;
            if (c == '\r' || c == '\n') {
                continue;
            }
            int bufSize = buffer.length();
            char lastChar = bufSize == 0 ? '\0' : buffer.charAt(bufSize - 1);
            if ((lastChar == '<' || lastChar == '>') && (c == ' ' || c == '\t' || c == '\f')) {
                continue;
            }
            if (lastChar == '<') {
                if (c == '/') {
                    // </xxx> 减少缩进
                    indent--;
                    buffer.setLength(bufSize - 1); // 去掉最后的<
                    if (!ignoreIndent) {
                        appendIndent(buffer, indent); // 添加缩进
                    }
                    buffer.append('<').append(c);
                } else if (c == '?') {
                    // <?xml version="1.0" encoding="UTF-8"?>
                    buffer.append(c);
                } else {
                    // <xxx> 增加缩进
                    buffer.setLength(bufSize - 1); // 去掉最后的<
                    appendIndent(buffer, indent); // 添加缩进
                    buffer.append('<').append(c);
                    indent++;
                }
                continue;
            }
            if (c == ' ' || c == '\t' || c == '\f') {
                if (!lastIsSpace) {
                    buffer.append(' ');
                }
                lastIsSpace = true;
                continue;
            }
            lastIsSpace = false;
            if (c == '<') {
                if (lastChar == '>') {
                    ignoreIndent = false;
                    // 处理掉之前的内容
                    buffer.append('\n');
                    writer.write(buffer.toString());
                    buffer.setLength(0);
                } else {
                    ignoreIndent = true;
                }
                // 重新开始
                buffer.append(c);
                // 下一步要看下一字符是什么
                continue;
            }
            if (c == '>') {
                buffer.append(c);
                if (lastChar == '/') {
                    indent--;
                }
            } else {
                buffer.append(c);
            }
        }
        if (buffer.length() > 0) {
            writer.write(buffer.toString());
            buffer.setLength(0);
        }
        writer.flush();
    }

    private static void appendIndent(StringBuilder buffer, int indent) {
        if (indent <= 0) {
            return;
        }
        for (int i = 0; i < indent; i++) {
            buffer.append("  ");
        }
    }
}
