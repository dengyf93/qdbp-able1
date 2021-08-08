package com.gitee.qdbp.tools.utils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class OgnlExpressionTest {

    @Test
    public void test() throws Exception {
        { // Java精度问题: 0.9-1=-0.09999999999999998
            double result = 0.9 - 1;
            System.out.printf("%-10s %s%n", "Java:", result);
        }
        { // Ognl支持BigDecimal: 0.9-1=-0.1
            String expression = "收入-支出";
            Map<String, Number> map = new HashMap<>();
            map.put("收入", 0.9);
            map.put("支出", 1);
            Object result = OgnlTools.evaluate(expression, map);
            System.out.printf("%-10s %s=%s%n", "Ognl:", "0.9-1", result);
            Assert.assertEquals(result, new BigDecimal("-0.1"));
        }
        { // 加法
            String expression = "x+y";
            Map<String, Number> map = new HashMap<>();
            map.put("x", 1);
            map.put("y", 3);
            Object result = OgnlTools.evaluate(expression, map);
            System.out.printf("%-10s %s=%s%n", "加法:", "1+3", result);
            Assert.assertEquals(result, new BigDecimal("4"));
        }
        { // 除法
            String expression = "x/y";
            Map<String, Number> map = new HashMap<>();
            map.put("x", 1);
            map.put("y", 3);
            Object result = OgnlTools.evaluate(expression, 4, map);
            System.out.printf("%-10s %s=%s%n", "除法:", "1/3", result);
            Assert.assertEquals(result, new BigDecimal("0.3333"));
        }
        { // 复杂表达式: 速动比率=(流动资产-存货-预付账款)/流动负债
            String expression = "(流动资产-存货-预付账款)/流动负债";
            Map<String, Number> map = new HashMap<>();
            map.put("流动资产", 1280);
            map.put("存货", 545);
            map.put("预付账款", 98);
            map.put("流动负债", 289);
            Object result = OgnlTools.evaluate(expression, 4, map);
            System.out.printf("%-10s %s%n", "速动比率:", result);
            Assert.assertEquals(result, new BigDecimal("2.2042"));
        }
        { // 结果不能是科学计数法
            String expression = "x*y";
            Map<String, Number> map = new HashMap<>();
            map.put("x", 2000000D);
            map.put("y", 30000000000L);
            Object result = OgnlTools.evaluate(expression, map);
            System.out.printf("%-10s %s=%s%n", "十倍数:", "2000000*30000000000", result);
            Assert.assertEquals(result.toString(), "60000000000000000");
        }
    }
}
