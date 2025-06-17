package com.gitee.qdbp.able.map.build;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildRegistry;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.BuildOptions;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRuleParser;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.NamingTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * Map构建参数注册中心
 *
 * @author zhaohuihua
 * @version 20250510
 */
class MapBuildRegistry implements BuildRegistry {

    /** 默认实例 **/
    public static final MapBuildRegistry defaults = new MapBuildRegistry();

    private final ModifyStatus modifyStatus = new ModifyStatus();

    /** 字段信息解析类 **/
    private FieldRuleParser fieldRuleParser;

    /** 构建选项解析类 **/
    private BuildOptions.Finder buildOptionFinder;

    /** 转换规则处理类实例容器 **/
    private final Map<String, FieldResolver> fieldResolverInstances = new LinkedHashMap<>();

    public MapBuildRegistry() {
        FieldResolverUtils.register(this);
    }

    /** 设置构建选项的解析类 **/
    public MapBuildRegistry setBuildOptionFinder(BuildOptions.Finder buildOptionFinder) {
        this.modifyStatus.checkModifiable();
        this.buildOptionFinder = buildOptionFinder;
        return this;
    }

    /** 获取构建选项的解析类 **/
    @Override
    public BuildOptions.Finder getBuildOptionFinder() {
        return buildOptionFinder != null ? buildOptionFinder : MapBuildOptions.Finder.defaults;
    }

    /** 获取字段信息解析类 **/
    @Override
    public FieldRuleParser getFieldRuleParser() {
        return fieldRuleParser != null ? fieldRuleParser : FieldRuleDefaultParser.defaults;
    }

    /** 设置字段信息解析类 **/
    @Override
    public MapBuildRegistry setFieldRuleParser(FieldRuleParser fieldRuleParser) {
        this.modifyStatus.checkModifiable();
        this.fieldRuleParser = fieldRuleParser;
        return this;
    }

    @Override
    public MapBuildRegistry addFieldResolvers(List<FieldResolver> resolvers) {
        for (FieldResolver resolver : resolvers) {
            addFieldResolver(resolver);
        }
        return this;
    }

    @Override
    public MapBuildRegistry addFieldResolver(FieldResolver resolver) {
        this.modifyStatus.checkModifiable();
        Class<?> clazz = resolver.getClass();
        Supports annotation = clazz.getAnnotation(Supports.class);
        if (annotation != null) {
            for (String ruleType : annotation.value()) {
                fieldResolverInstances.put(ruleType, resolver);
            }
        } else {
            String className = clazz.getSimpleName();
            if (className.startsWith("FieldResolverFor")) {
                String suffix = StringTools.removePrefix(className, "FieldResolverFor");
                String ruleType = NamingTools.decapitalize(suffix);
                fieldResolverInstances.put(ruleType, resolver);
            } else {
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                        .setDetails("RuleTypeNotFound for [{}]", className);
            }
        }
        return this;
    }

    /** 增加转换规则处理类 **/
    @Override
    public MapBuildRegistry addFieldResolver(String ruleType, FieldResolver resolver) {
        this.modifyStatus.checkModifiable();
        fieldResolverInstances.put(ruleType, resolver);
        return this;
    }

    /** 查找转换规则处理类 **/
    @Override
    public FieldResolver findFieldRuleResolver(String ruleType) {
        FieldResolver resolver = fieldResolverInstances.get(ruleType);
        if (resolver == null) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("FieldResolver not found by ruleType={}", ruleType);
        }
        return resolver;
    }

    @Override
    public MapBuildRegistry lockToUnmodifiable() {
        this.modifyStatus.lockToUnmodifiable();
        return this;
    }

    @Override
    public MapBuildRegistry copy() {
        MapBuildRegistry instance = new MapBuildRegistry();
        instance.setFieldRuleParser(ConvertTools.tryCopyObject(fieldRuleParser));
        instance.setBuildOptionFinder(ConvertTools.tryCopyObject(buildOptionFinder));
        for (Map.Entry<String, FieldResolver> entry : fieldResolverInstances.entrySet()) {
            instance.addFieldResolver(entry.getKey(), ConvertTools.tryCopyObject(entry.getValue()));
        }
        return instance;
    }
}
