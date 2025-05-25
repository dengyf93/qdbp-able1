package com.gitee.qdbp.able.map.build;

import java.math.BigDecimal;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.NumberTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 数字格式转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("number")
public class FieldResolverForNumber implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForNumber defaults = new FieldResolverForNumber();

    /**
     * 数字格式转换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @number(rate:10000,decimal:2,suffix:万元)
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return fieldValue;
        }
        NumberTools.FormatInfo formatInfo = NumberTools.FormatInfo.valueOf(rule.getParams());
        if (fieldValue instanceof Number) {
            return NumberTools.format((Number) fieldValue, formatInfo);
        } else if (fieldValue instanceof String && StringTools.isNumber((String) fieldValue)) {
            return NumberTools.format(new BigDecimal((String) fieldValue), formatInfo);
        } else {
            return null;
        }
    }
}