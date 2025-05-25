package com.gitee.qdbp.able.map.build;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.NumberTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段值数字计算
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports({"add", "subtract", "multiply", "divide"})
public class FieldResolverForMath implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForMath defaults = new FieldResolverForMath();

    /**
     * 字段值数字计算
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @add(100) 或 @subtract(100) 或 @multiply(100) 或 @divide(100)
    // 或 @divide(10000,2) // 2表示保留2位小数
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(rule.getParams())) {
            return fieldValue;
        }
        Number number = null;
        if (fieldValue instanceof Number) {
            number = (Number) fieldValue;
        } else if (fieldValue instanceof String) {
            number = NumberTools.toNumber((String) fieldValue, null);
        }
        if (number == null) {
            return fieldValue;
        }
        BigDecimal source = new BigDecimal(number.toString());
        BigDecimal another = NumberTools.clearTrailingZeros(new BigDecimal(rule.getParams().get(0)));
        BigDecimal result = source;
        switch (rule.getRuleType()) {
            case "add":
                result = source.add(another);
                break;
            case "subtract":
                result = source.subtract(another);
                break;
            case "multiply":
                result = source.multiply(another);
                break;
            case "divide":
                if (another.compareTo(BigDecimal.ONE) == 0) {
                    return result;
                }
                int scale = 4;
                boolean clearTrailingZeros = true;
                // 第2个参数是保留小数位数
                if (rule.getParams().size() > 1 && StringTools.isDigit(rule.getParams().get(1))) {
                    scale = Integer.parseInt(rule.getParams().get(1));
                    clearTrailingZeros = false;
                }
                result = source.divide(another, scale, RoundingMode.HALF_UP);
                if (clearTrailingZeros) {
                    result = NumberTools.clearTrailingZeros(result);
                }
                break;
            default:
                break;
        }
        return result;
    }
}