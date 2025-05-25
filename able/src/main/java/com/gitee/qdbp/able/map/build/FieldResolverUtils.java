package com.gitee.qdbp.able.map.build;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRuleRegistry;

/**
 * 字段转换规则工具类
 *
 * @author zhaohuihua
 * @version 20250510
 */
class FieldResolverUtils {

    /** 注册框架默认的转换规则 **/
    public static void register(FieldRuleRegistry registry) {
        // @date() 或 @date(yyyyMMdd) 或 @date(start:day) 或 @date(end:day) 或 @date(calc:-2M+3d)
        registry.addFieldResolver(FieldResolverForDate.defaults);

        // @nvl({field:'amount'}, {field:'../amount'}, 0)
        registry.addFieldResolver(FieldResolverForNvl.defaults);

        // @trim()
        registry.addFieldResolver(FieldResolverForTrim.defaults);

        // @format(yyyy年MM月dd日) / @format(#,###.00)
        registry.addFieldResolver(FieldResolverForFormat.defaults);

        // @number(rate:10000,decimal:2,suffix:万元)
        registry.addFieldResolver(FieldResolverForNumber.defaults);

        // @append(万元)
        // @append({ separator:' ',field:'amountUnit -> @dict(AMOUNT_UNIT)' })
        // @prepend语法同@append
        registry.addFieldResolver(FieldResolverForPend.defaults);

        // @to(list) / @to(string) / @to(int) / @to(double) / @to(number)
        registry.addFieldResolver(FieldResolverForTo.defaults);

        // @map( { 1:男; 2:女; else:未知 } )
        // @map( { 01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年 } )
        // @map( { 'null':'{xxxField}'; 'else':'{yyyField}' } )
        registry.addFieldResolver(FieldResolverForMap.defaults);

        // @replace(/^\d+[.、])\s*/, '') // 清除开头的数字序号
        registry.addFieldResolver(FieldResolverForReplace.defaults);

        // @rate(10000)
        registry.addFieldResolver(FieldResolverForRate.defaults);

        // @add(100) 或 @subtract(100) 或 @multiply(100) 或 @divide(100)
        // 或 @divide(10000,2) // 2表示保留2位小数
        registry.addFieldResolver(FieldResolverForMath.defaults);

        // @parseAsMap() / parseAsMaps()
        registry.addFieldResolver(FieldResolverForJsonString.defaults);
    }
}
