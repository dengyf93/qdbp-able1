package com.gitee.qdbp.tools.utils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.model.reusable.StackWrapper;

/**
 * Ognl计算测试类
 *
 * @author zhaohuihua
 * @version 20210808
 */
@Test
public class OgnlEvaluatorTest {

    @Test
    public void test() {
        Map<String, Object> user = new HashMap<>();
        user.put("email", "abc@dd.com");
        Map<String, Object> map = new HashMap<>();
        map.put("user", user);

        // 支持静态方法引用
        OgnlEvaluator evaluator = new OgnlEvaluator();
        // 先引用class
        evaluator.addImportClass("com.gitee.qdbp.tools.utils.StringTools");
        // 再在表达式中使用
        Object isEmail = evaluator.evaluate("@StringTools.isEmail(user.email)", map);
        System.out.println("isEmail=" + isEmail);
        Assert.assertEquals(isEmail, Boolean.TRUE, "isEmail");

        user.put("x", 100);
        user.put("y", 200);
        // 添加自定义函数
        evaluator.setStackFunction(CustomizedFunctions.class);
        // 自定义函数sum来自CustomizedFunctions
        Object sum = evaluator.evaluate("@sum(user.x,user.y,user.z,300)", map);
        System.out.println("sum=" + sum);
        Assert.assertEquals(sum, new BigDecimal("600"), "sum result");
        // 自定义函数has来自StackWrapper, 判断KEY是否存在
        Object has = evaluator.evaluate("@has(user.a.b.c)", map);
        System.out.println("has=" + has);
        Assert.assertEquals(has, Boolean.FALSE, "@has(user.a.b.c)");
    }

    protected static class CustomizedFunctions extends StackWrapper {

        public CustomizedFunctions(Map<String, Object> map) {
            super(map);
        }

        public Number sum(Number a, Number b, Number c, Number d) {
            BigDecimal result = new BigDecimal(0);
            if (a != null) {
                result = result.add(new BigDecimal(a.toString()));
            }
            if (b != null) {
                result = result.add(new BigDecimal(b.toString()));
            }
            if (c != null) {
                result = result.add(new BigDecimal(c.toString()));
            }
            if (d != null) {
                result = result.add(new BigDecimal(d.toString()));
            }
            return result;
        }
    }
}
