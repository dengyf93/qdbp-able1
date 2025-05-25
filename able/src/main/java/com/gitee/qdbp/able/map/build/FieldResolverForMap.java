package com.gitee.qdbp.able.map.build;

import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段值map映射转换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("map")
public class FieldResolverForMap implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForMap defaults = new FieldResolverForMap();

    /**
     * 字段值map映射转换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @map( { 1:男, 2:女, else:未知 } )
    // @map( { '01,02,03,04,05,06':上半年, '07,08,09,10,11,12':下半年 } )
    // @map( { 'null':'${xxxField}', 'else':'${yyyField}' } )
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return fieldValue;
        }
        // 将参数解析为Map格式
        Map<String, Object> map = parseJsonLikenessParams(rule, context);
        // 将字段值转换为映射目标值
        String stringValue = fieldValue == null ? null : fieldValue.toString();
        Object mappedValue = MapTools.resolveFieldValue(map, stringValue, true);
        if (mappedValue instanceof String) {
            // 如果目标值是字符串, 走一次取值逻辑
            // @map( { 'null':'${xxxField}', 'else':'${yyyField}' } )
            String configField = context.field().getConfigField();
            FieldResult result = context.parseFieldValue(configField, (String) mappedValue, BuildOptions.MODE_A);
            mappedValue = result.getFieldValue();
        }
        return mappedValue;
    }

    /** 将参数解析为Map格式 **/
    private static Map<String, Object> parseJsonLikenessParams(FieldRule rule, FieldContext context) {
        String ruleKey = context.field().getConfigField() + " -> @" + rule.getRuleType() + "()";
        Map<String, Object> map = new LinkedHashMap<>();
        for (String param : rule.getParams()) {
            map.putAll(RuleTools.parseJsonLikeness(ruleKey, param));
        }
        return map;
    }
}