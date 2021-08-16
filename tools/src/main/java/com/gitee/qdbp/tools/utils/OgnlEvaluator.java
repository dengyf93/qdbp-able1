package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.able.exception.FormatException;
import com.gitee.qdbp.able.model.reusable.ExpressionContext;
import com.gitee.qdbp.able.model.reusable.StackWrapper;

/**
 * Ognl计算处理类<br>
 * 支持静态方法引用; 支持自定义函数<br>
 * 例子详见OgnlEvaluatorTest
 *
 * @author zhaohuihua
 * @version 20210808
 */
public class OgnlEvaluator extends ExpressionContext {

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public Object evaluate(String expression) throws FormatException {
        return doEvaluate(expression, OgnlTools.RESULT_SCALE, OgnlTools.CALC_SCALE, null);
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
        return doEvaluate(expression, OgnlTools.RESULT_SCALE, OgnlTools.CALC_SCALE, root);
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
        return doEvaluate(expression, scale, OgnlTools.CALC_SCALE, root);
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
        return doEvaluate(expression, null, useBigDecimal ? OgnlTools.CALC_SCALE : null, root);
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
        Map<String, Object> map = new HashMap<>();
        if (root != null && !root.isEmpty()) {
            map.putAll(root);
        }

        // 将值栈自身以ThisStack为名保存至栈中, 以实现在业务侧自定义值栈自身的函数, 如@contains(user.name)
        // BaseContext.parseStackFunction将@contains(user.name)替换为ThisStack.contains('user.name')
        StackWrapper thisStack = createStackWrapperInstance(map);
        map.put("ThisStack", thisStack);

        return OgnlTools.doEvaluate(newExpression, resultScale, calcScale, map);
    }
}
