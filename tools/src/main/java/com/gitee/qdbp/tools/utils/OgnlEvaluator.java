package com.gitee.qdbp.tools.utils;

import java.util.Map;
import com.gitee.qdbp.able.model.reusable.ExpressionExecutor;

/**
 * Ognl计算处理类<br>
 * 支持静态方法引用; 支持自定义函数<br>
 * 例子详见OgnlEvaluatorTest
 *
 * @author zhaohuihua
 * @version 20210808
 */
public class OgnlEvaluator extends ExpressionExecutor {

    @Override
    protected Object evaluate(String expression, Integer resultScale, Integer calcScale, Map<String, Object> root) {
        return OgnlTools.doEvaluate(expression, resultScale, calcScale, root);
    }
}
