package com.gitee.qdbp.able.map.build;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRuleRegistry;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * 字段转换规则工具类
 *
 * @author zhaohuihua
 * @version 20250510
 */
class FieldResolverUtils {

    /** 注册框架默认的转换规则 **/
    public static void register(FieldRuleRegistry registry) {
        // 查找默认的FieldResolver实现类
        List<FieldResolver> resolvers = findDefaultFieldResolvers();
        registry.addFieldResolvers(resolvers);

        // 扫描其他包下的FieldResolver实现类
        String pkg = "com.gitee.qdbp";
        List<String> excludes = resolveClassNames(resolvers);
        scanPackageFieldResolvers(registry, pkg, excludes);
    }

    /** 查找默认的FieldResolver实现类 **/
    private static List<FieldResolver> findDefaultFieldResolvers() {
        List<FieldResolver> resolvers = new ArrayList<>();

        // @date() 或 @date(yyyyMMdd) 或 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
        resolvers.add(FieldResolverForDate.defaults);

        // @nvl({field:'amount'}, {field:'../amount'}, 0)
        resolvers.add(FieldResolverForNvl.defaults);

        // @trim()
        resolvers.add(FieldResolverForTrim.defaults);

        // @format(yyyy年MM月dd日) / @format(#,###.00)
        resolvers.add(FieldResolverForFormat.defaults);

        // @number(rate:10000,decimal:2,suffix:万元)
        resolvers.add(FieldResolverForNumber.defaults);

        // @append(万元)
        // @append({ separator:' ',field:'amountUnit -> @dict(AMOUNT_UNIT)' })
        // @prepend语法同@append
        resolvers.add(FieldResolverForPend.defaults);

        // @to(list) / @to(string) / @to(int) / @to(double) / @to(number)
        resolvers.add(FieldResolverForTo.defaults);

        // @join() / @join('|')
        resolvers.add(FieldResolverForJoin.defaults);

        // @map( { 1:男; 2:女; else:未知 } )
        // @map( { 01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年 } )
        // @map( { 'null':'{xxxField}'; 'else':'{yyyField}' } )
        resolvers.add(FieldResolverForMap.defaults);

        // @replace(/^\d+[.、])\s*/, '') // 清除开头的数字序号
        resolvers.add(FieldResolverForReplace.defaults);

        // @rate(10000)
        resolvers.add(FieldResolverForRate.defaults);

        // @add(100) 或 @subtract(100) 或 @multiply(100) 或 @divide(100)
        // 或 @divide(10000,2) // 2表示保留2位小数
        resolvers.add(FieldResolverForMath.defaults);

        // @parseAsMap() / parseAsMaps()
        resolvers.add(FieldResolverForJsonString.defaults);
        return resolvers;
    }

    /** 扫描指定包下的FieldResolver实现类 **/
    private static void scanPackageFieldResolvers(FieldRuleRegistry registry, String pkg, List<String> excludes) {
        List<String> files = PathTools.scanClassResources(pkg, "FieldResolverFor*.class");
        for (String filePath : files) {
            String className = PathTools.removeExtension(filePath);
            className = className.replace('/', '.');
            if (excludes.contains(className)) {
                continue;
            }
            Class<?> clazz;
            try {
                clazz = Class.forName(className);
            } catch (ClassNotFoundException e) {
                continue;
            }
            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers())) {
                continue;
            }
            if (FieldResolver.class.isAssignableFrom(clazz)) {
                FieldResolver instance = createFieldResolver(clazz);
                if (instance != null) {
                    registry.addFieldResolver(instance);
                }
            }
        }
    }

    /** 创建FieldResolver类实例 **/
    private static FieldResolver createFieldResolver(Class<?> clazz) {
        Field defaults = ReflectTools.findField(clazz, "defaults");
        if (defaults != null && FieldResolver.class.isAssignableFrom(defaults.getType())
                && Modifier.isStatic(defaults.getModifiers())) {
            Object fieldValue = ReflectTools.getFieldValue(clazz, defaults);
            if (fieldValue instanceof FieldResolver) {
                return (FieldResolver) fieldValue;
            }
        } else {
            Object instance = ClassTools.newInstance(clazz);
            if (instance instanceof FieldResolver) {
                return (FieldResolver) instance;
            }
        }
        return null;
    }

    /** 获取类全名 **/
    private static List<String> resolveClassNames(List<?> resolvers) {
        List<String> result = new ArrayList<>();
        for (Object object : resolvers) {
            String className = object.getClass().getName();
            result.add(className);
        }
        return result;
    }
}
