package com.gitee.qdbp.tools.instance;

import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.beans.KeyValue;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.OgnlTools;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 取指定字段值,计算test表达式,满足条件时返回then值,不满足条件时返回else值(else值未指定时返回value)<br>
 * fieldName : ${targetField} -> &#64;when({ test,then,else })<pre>
 * 示例1: fieldName : ${targetField} -> &#64;when({ target:'A',then:'${xxxField}',else:'${yyyField}' })
 * 示例2: fieldName : ${targetField} -> &#64;when({ target:'${anotherField}',then:'${xxxField}',else:'${yyyField}' })
 * 示例3: fieldName : ${targetField} -> &#64;when({ test:'value=="A" or value=="B"',then:'${xxxField}',else:'未知' })
 * 参数target: 配置比较目标, 可以配置常量或取值字段
 * 参数test: 配置判断表达式, 使用ognl运算, 当前值变量为value
 * 参数then: 满足条件时返回的值; 可以指定字段名, 格式为 then:'${fieldName}'
 * 参数else: 不满足条件时返回的值; 不传时默认返回value; 可以指定字段名, 格式为 else:'${fieldName}'
 * </pre>
 *
 * @author zhaohuihua
 * @version 20250615
 */
@Supports("when")
public class FieldResolverForWhen implements FieldResolver {

    @Override
    public Object resolveFieldValue(Object value, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return value;
        }
        // 将参数解析为Map格式
        Map<String, Object> map = context.parseJsonLikenessParams(rule);

        String testExpression = MapTools.getString(map, "test");
        Object targetField = map.get("target");
        Object thenField = MapTools.getString(map, "then");
        Object elseField = MapTools.getString(map, "else");
        if (VerifyTools.isAllBlank(targetField, testExpression)) {
            // 既没有test也没有target, 无法处理, 返回原值
            return value;
        }
        if (VerifyTools.isBlank(thenField)) {
            // 没有then表达式, 无法处理, 返回原值
            return value;
        }
        // 计算test表达式
        boolean testValue = false;
        if (VerifyTools.isNotBlank(testExpression)) {
            testValue = evalTestExpression(value, testExpression, context);
        } else if (VerifyTools.isNotBlank(targetField)) {
            // 计算target表达式
            testValue = evalTargetExpression(value, targetField, context);
        }
        if (testValue) {
            // 满足条件, 返回then表达式的值
            return parseFieldValue(value, thenField, context);
        } else if (VerifyTools.isNotBlank(elseField)) {
            // 不满足条件, 返回else表达式的值
            return parseFieldValue(value, elseField, context);
        } else {
            // else值未指定时返回value
            return value;
        }
    }

    /** 计算测试表达式 **/
    protected boolean evalTestExpression(Object value, String test, FieldContext context) {
        String expression = RuleTools.unwrapOgnlExpression(test);
        if (expression == null) {
            expression = test;
        }
        Map<String, Object> data = resolveDataParams(value, context);
        Object target = OgnlTools.evaluate(expression, data);
        if (target instanceof Boolean) {
            return (Boolean) target;
        } else {
            return false;
        }
    }

    /** 计算value与目标字段值是否相等 **/
    protected boolean evalTargetExpression(Object value, Object targetField, FieldContext context) {
        Object target = parseFieldValue(value, targetField, context);
        return RuleTools.lenientEquals(value, target);
    }

    /** 计算表达式的值 **/
    protected KeyValue<Boolean> evalExpressionValue(Object value, String test, FieldContext context) {
        String fieldExpression = RuleTools.unwrapFieldExpression(test);
        String type;
        Object target;
        if (fieldExpression != null) {
            // test配置的是取值字段: '${anotherField}'
            type = "field";
            // 解析字段值
            String configField = context.field().getConfigField();
            Map<String, Object> data = resolveDataParams(value, context);
            FieldResult temp = context.using(data).parseFieldValue(configField, test, BuildOptions.MODE_A);
            target = temp.getFieldValue();
        } else {
            String ognlExpression = RuleTools.unwrapOgnlExpression(test);
            // test配置的是表达式: '${value=="A" or value=="B"}'
            if (ognlExpression == null) {
                return null;
            }
            // 计算ognl表达式
            type = "ognl";
            Map<String, Object> data = resolveDataParams(value, context);
            target = OgnlTools.evaluate(ognlExpression, data);
        }
        boolean result;
        if (target instanceof Boolean && !(value instanceof Boolean)) {
            // 计算结果为Boolean, 但取值value不是Boolean, 返回计算结果
            result = (Boolean) target;
        } else {
            // 计算结果不是Boolean, 判断取值value与计算结果是否相等
            result = RuleTools.lenientEquals(value, target);
        }
        return new KeyValue<>(type, result);
    }

    /** 解析字段表达式 **/
    protected Object parseFieldValue(Object value, Object target, FieldContext context) {
        if (!(target instanceof String)) {
            return target;
        }
        String targetField = (String) target;
        String configField = context.field().getConfigField();
        KeyValue<Object> instance = context.parseNewInstance(targetField);
        if (instance != null) {
            return instance.getValue();
        }
        Map<String, Object> data = MapTools.create("value", value);
        FieldResult result = context.using(data).parseFieldValue(configField, targetField, BuildOptions.MODE_C);
        return result.getFieldValue();
    }

    /** 获取表达式计算参数 **/
    protected Map<String, Object> resolveDataParams(Object value, FieldContext context) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.putAll(context.root());
        map.putAll(context.current());
        map.put("value", value);
        return map;
    }
}