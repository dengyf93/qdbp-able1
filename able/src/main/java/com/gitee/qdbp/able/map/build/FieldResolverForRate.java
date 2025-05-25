package com.gitee.qdbp.able.map.build;

import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段值比例转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("rate")
public class FieldResolverForRate implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForRate defaults = new FieldResolverForRate();

    /**
     * 字段值比例转换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @rate(10000)
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return fieldValue;
        }
        if (!StringTools.isNumber(rule.getParams().get(0))) {
            return fieldValue;
        }

        // 转换为乘法规则
        String ruleType = "multiply";
        FieldRule multiply = rule.mockAs(ruleType, rule.getParams());
        FieldResolver resolver = context.findFieldRuleResolver(ruleType);
        return resolver.resolveFieldValue(fieldValue, multiply, context);
    }
}