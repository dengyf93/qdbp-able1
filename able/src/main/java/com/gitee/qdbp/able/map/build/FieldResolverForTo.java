package com.gitee.qdbp.able.map.build;

import java.util.ArrayList;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.NumberTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段值类型转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("to")
public class FieldResolverForTo implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForTo defaults = new FieldResolverForTo();

    /**
     * 字段值类型转换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @to(list) / @to(string) / @to(int) / @to(double) / @to(number)
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return null;
        }
        String target = rule.getParams().get(0);
        if (VerifyTools.isBlank(fieldValue)) {
            if ("list".equals(target)) {
                return new ArrayList<>();
            } else {
                return null;
            }
        }
        switch (target) {
            case "list":
                if (fieldValue instanceof String) {
                    return StringTools.splits((String) fieldValue);
                } else {
                    return ConvertTools.parseList(fieldValue);
                }
            case "string":
                return ConvertTools.toString(fieldValue);
            case "json":
                return JsonTools.toJsonString(fieldValue);
            case "int":
            case "integer": {
                String string = ConvertTools.toString(fieldValue);
                return NumberTools.toInteger(string, null);
            }
            case "long": {
                String string = ConvertTools.toString(fieldValue);
                return NumberTools.toLong(string, null);
            }
            case "float": {
                String string = ConvertTools.toString(fieldValue);
                return NumberTools.toFloat(string, null);
            }
            case "double": {
                String string = ConvertTools.toString(fieldValue);
                return NumberTools.toDouble(string, null);
            }
            case "number": {
                String string = ConvertTools.toString(fieldValue);
                return NumberTools.toNumber(string, null);
            }
            case "bool":
            case "boolean": {
                String string = ConvertTools.toString(fieldValue);
                return ConvertTools.toBoolean(string, null);
            }
            default: {
                try {
                    Class<?> clazz = Class.forName(target);
                    return JsonTools.convert(fieldValue, clazz);
                } catch (Exception e) {
                    return null;
                }
            }
        }
    }
}