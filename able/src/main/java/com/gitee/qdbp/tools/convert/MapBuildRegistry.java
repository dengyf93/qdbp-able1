package com.gitee.qdbp.tools.convert;

import java.util.LinkedHashMap;
import java.util.Map;
import com.gitee.qdbp.tools.convert.MapBuilder.BuildRegistry;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldResolver;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldRuleParser;

/**
 * Map构建参数注册中心
 *
 * @author zhaohuihua
 * @version 20250510
 */
class MapBuildRegistry implements BuildRegistry {

    /** 字段信息解析类 **/
    private FieldRuleParser fieldRuleParser;

    /** 转换规则处理类实例容器 **/
    private final Map<String, FieldResolver> fieldResolverInstances = new LinkedHashMap<>();

    public MapBuildRegistry() {
        FieldResolverUtils.register(this);
    }

    /** 获取字段信息解析类 **/
    @Override
    public FieldRuleParser getFieldRuleParser() {
        return fieldRuleParser != null ? fieldRuleParser : FieldRuleParser.defaults;
    }

    /** 设置字段信息解析类 **/
    @Override
    public void setFieldRuleParser(FieldRuleParser fieldRuleParser) {
        this.fieldRuleParser = fieldRuleParser;
    }

    /** 增加转换规则处理类 **/
    @Override
    public MapBuildRegistry addFieldResolver(String ruleType, FieldResolver resolver) {
        fieldResolverInstances.put(ruleType, resolver);
        return this;
    }

    /** 查找转换规则处理类 **/
    @Override
    public FieldResolver findFieldRuleResolver(String ruleType) {
        return fieldResolverInstances.get(ruleType);
    }
}
