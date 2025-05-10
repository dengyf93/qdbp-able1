package com.gitee.qdbp.tools.convert;
import com.gitee.qdbp.tools.convert.MapBuilder.FieldRuleRegistry;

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
        registry.addFieldResolver("date", FieldResolverForDate.defaults);

        // @nvl({field:'amount'}, {field:'../amount'}, 0)
        registry.addFieldResolver("nvl", FieldResolverForNvl.defaults);

        // @trim()
        registry.addFieldResolver("trim", FieldResolverForTrim.defaults);

        // @format(yyyy年MM月dd日) / @format(#,###.00)
        registry.addFieldResolver("format", FieldResolverForFormat.defaults);

        // @number(rate:10000,decimal:2,suffix:万元)
        registry.addFieldResolver("number", FieldResolverForNumber.defaults);

        // @append(万元)
        // @append({ separator:' ',field:'amountUnit -> @dict(AMOUNT_UNIT)' })
        registry.addFieldResolver("append", FieldResolverForPend.defaults);
        // @prepend语法同@append
        registry.addFieldResolver("prepend", FieldResolverForPend.defaults);

        // @to(list) / @to(string) / @to(int) / @to(double) / @to(number)
        registry.addFieldResolver("to", FieldResolverForTo.defaults);

        // @map( { 1:男; 2:女; else:未知 } )
        // @map( { 01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年 } )
        // @map( { 'null':'{xxxField}'; 'else':'{yyyField}' } )
        registry.addFieldResolver("map", FieldResolverForMap.defaults);

        // @replace(/^\d+[.、])\s*/, '') // 清除开头的数字序号
        registry.addFieldResolver("replace", FieldResolverForReplace.defaults);

        // @rate(10000)
        registry.addFieldResolver("rate", FieldResolverForRate.defaults);

        // @add(100) 或 @subtract(100) 或 @multiply(100) 或 @divide(100)
        // 或 @divide(10000,2) // 2表示保留2位小数
        registry.addFieldResolver("add", FieldResolverForMath.defaults);
        registry.addFieldResolver("subtract", FieldResolverForMath.defaults);
        registry.addFieldResolver("multiply", FieldResolverForMath.defaults);
        registry.addFieldResolver("divide", FieldResolverForMath.defaults);

        // @parseAsMap() / parseAsMaps()
        registry.addFieldResolver("parseAsMap", FieldResolverForJsonString.defaults);
        registry.addFieldResolver("parseAsMaps", FieldResolverForJsonString.defaults);
    }
}
