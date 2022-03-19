package com.gitee.qdbp.able.model.reusable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.able.exception.FormatException;

/**
 * ExpressionExecutor
 *
 * @author zhaohuihua
 * @version 20210808
 */
public abstract class ExpressionExecutor extends ExpressionContext {

    private static final Integer RESULT_SCALE = null;
    private static final Integer CALC_SCALE = 18;

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression) throws FormatException {
        return doEvaluate(expression, RESULT_SCALE, CALC_SCALE, null);
    }

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression, Map<String, Object> root) throws FormatException {
        return doEvaluate(expression, RESULT_SCALE, CALC_SCALE, root);
    }

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @param scale 结果保留几位小数 (只在结果是数字时生效)
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression, int scale, Map<String, Object> root) throws FormatException {
        return doEvaluate(expression, scale, CALC_SCALE, root);
    }

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @param resultScale 结果保留几位小数 (只在结果是数字时生效)
     * @param calcScale 计算过程中的数字保留几位小数
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression, int resultScale, int calcScale, Map<String, Object> root)
            throws FormatException {
        return doEvaluate(expression, resultScale, calcScale, root);
    }

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @param useBigDecimal 是否转换为BigDecimal以解决浮点数计算精度的问题
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression, boolean useBigDecimal, Map<String, Object> root) throws FormatException {
        return doEvaluate(expression, null, useBigDecimal ? CALC_SCALE : null, root);
    }

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 表达式
     * @param resultScale 结果保留几位小数 (只在结果是数字时生效)
     * @param calcScale 计算过程中的数字保留几位小数
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    protected Object doEvaluate(String expression, Integer resultScale, Integer calcScale, Map<String, Object> root)
            throws FormatException {
        // 替换静态方法及自定义方法名
        String newExpression = replaceCustomizedFunctions(expression);
        ExpressionMap map = new ExpressionMap();
        if (root != null && !root.isEmpty()) {
            map.putAll(root);
        }

        // 将值栈自身以ThisStack为名保存至栈中, 以实现在业务侧自定义值栈自身的函数, 如@contains(user.name)
        // BaseContext.parseStackFunction将@contains(user.name)替换为ThisStack.contains('user.name')
        StackWrapper thisStack = createStackWrapperInstance(map);
        map.put("ThisStack", thisStack);

        return evaluate(newExpression, resultScale, calcScale, map);
    }

    protected abstract Object evaluate(String expression, Integer resultScale, Integer calcScale,
            Map<String, Object> root);

    /**
     * 如果对象是数字, 则转换为BigDecimal
     * @param object 目标对象
     * @param scale 小数位数
     * @return 最终结果
     */
    public static Object tryConvertToDecimal(Object object, Integer scale) {
        if (object instanceof BigDecimal) {
            BigDecimal number = (BigDecimal) object;
            if (number.scale() >= scale) {
                return number;
            } else {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP);
            }
        } else if (object instanceof BigInteger) {
            return new BigDecimal(object.toString()).setScale(scale, BigDecimal.ROUND_HALF_UP);
        } else if (object instanceof Number) {
            return new BigDecimal(String.valueOf(object)).setScale(scale, BigDecimal.ROUND_HALF_UP);
        } else {
            return object;
        }
    }

    /**
     * 如果对象是数字, 则设置数字的精度
     * @param object 目标对象
     * @param scale 小数位数
     * @return 最终结果
     */
    public static Object trySetDecimalScale(Object object, Integer scale) {
        if (object instanceof BigDecimal) {
            BigDecimal number = (BigDecimal) object;
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP);
            }
        } else if (object instanceof Double) {
            BigDecimal number = new BigDecimal(String.valueOf(object));
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP).doubleValue();
            }
        } else if (object instanceof Float) {
            BigDecimal number = new BigDecimal(String.valueOf(object));
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP).floatValue();
            }
        }
        return object;
    }

    /**
     * 清除科学计数法
     * @param number 目标数字
     * @return 最终结果
     */
    public static BigDecimal clearTrailingZeros(BigDecimal number) {
        number = number.stripTrailingZeros();
        // new BigDecimal(20000).stripTrailingZeros(); = 2E+4 (科学计数法)
        // 此时precision=1,scale=-4; 需要将scale设置为0
        if (number.scale() < 0) {
            number = number.setScale(0, BigDecimal.ROUND_HALF_UP);
        }
        return number;
    }
}
