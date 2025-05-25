package com.gitee.qdbp.able.map.build;

import java.util.Calendar;
import java.util.Date;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 日期字段值转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("date")
public class FieldResolverForDate implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForDate defaults = new FieldResolverForDate();

    /**
     * 解析日期值
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @date() 或 @date(yyyyMMdd) 或 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (fieldValue == null) {
            return null;
        }
        if (fieldValue instanceof Date) {
            Date date = (Date) fieldValue;
            if (VerifyTools.isBlank(rule.getParams())) {
                // @date() 已经是日期型, 又没有参数, 没法转换
                return date;
            } else {
                try {
                    // 支持 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
                    return doCalcDateValue(date, rule.getParams().get(0));
                } catch (Exception e) {
                    return fieldValue;
                }
            }
        }

        String source;
        if (fieldValue instanceof String) {
            source = (String) fieldValue;
        } else if (fieldValue instanceof Number) {
            source = fieldValue.toString();
        } else {
            return fieldValue;
        }
        try {
            if (VerifyTools.isBlank(rule.getParams())) {
                // @date()
                return DateTools.parse(source);
            } else {
                // @date(yyyyMMdd) 或 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
                return doParseDateValue(source, rule.getParams().get(0));
            }
        } catch (Exception e) {
            return fieldValue;
        }
    }

    /** 解析日期值 **/
    // @date(yyyyMMdd) 或 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
    protected Date doParseDateValue(String source, String pattern) {
        if (pattern.startsWith("calc:")) {
            Date date = DateTools.parse(source);
            return DateTools.calculate(date, pattern);
        } else if (pattern.startsWith("start:")) {
            Date date = DateTools.parse(source);
            return parseDateToFirstTime(date, pattern);
        } else if (pattern.startsWith("end:")) {
            Date date = DateTools.parse(source);
            return parseDateToEndTime(date, pattern);
        } else {
            return DateTools.parse(source, pattern);
        }
    }

    /** 计算日期值 **/
    // @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
    protected Date doCalcDateValue(Date date, String pattern) {
        if (pattern.startsWith("calc:")) {
            return DateTools.calculate(date, pattern);
        } else if (pattern.startsWith("start:")) {
            return parseDateToFirstTime(date, pattern);
        } else if (pattern.startsWith("end:")) {
            return parseDateToEndTime(date, pattern);
        } else {
            return date;
        }
    }

    protected Date parseDateToFirstTime(Date date, String pattern) {
        String type = StringTools.getSuffixAtFirst(pattern, ':');
        switch (type) {
            case "day":
                return DateTools.toFirstTime(date, Calendar.DAY_OF_MONTH);
            case "year":
                return DateTools.toFirstTime(date, Calendar.YEAR);
            case "month":
                return DateTools.toFirstTime(date, Calendar.MONTH);
            case "hour":
                return DateTools.toFirstTime(date, Calendar.HOUR_OF_DAY);
            case "minute":
                return DateTools.toFirstTime(date, Calendar.MINUTE);
            case "second":
                return DateTools.toFirstTime(date, Calendar.SECOND);
            default:
                throw new IllegalArgumentException("Invalid time pattern -> @date(" + pattern + ")");
        }
    }

    protected Date parseDateToEndTime(Date date, String pattern) {
        String type = StringTools.getSuffixAtFirst(pattern, ':');
        switch (type) {
            case "day":
                return DateTools.toLastTime(date, Calendar.DAY_OF_MONTH);
            case "year":
                return DateTools.toLastTime(date, Calendar.YEAR);
            case "month":
                return DateTools.toLastTime(date, Calendar.MONTH);
            case "hour":
                return DateTools.toLastTime(date, Calendar.HOUR_OF_DAY);
            case "minute":
                return DateTools.toLastTime(date, Calendar.MINUTE);
            case "second":
                return DateTools.toLastTime(date, Calendar.SECOND);
            default:
                throw new IllegalArgumentException("Invalid time pattern -> @date(" + pattern + ")");
        }
    }
}