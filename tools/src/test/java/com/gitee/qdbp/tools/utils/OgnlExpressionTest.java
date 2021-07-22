package com.gitee.qdbp.tools.utils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class OgnlExpressionTest {

    public static void main(String[] args) throws Exception {
        { // Java精度问题: 0.9-1=-0.09999999999999998
            double result = 0.9 - 1;
            System.out.printf("%-10s %s%n", "Java:", result);
        }
        { // Ognl支持BigDecimal: 0.9-1=-0.1
            String expression = "收入-支出";
            Map<String, BigDecimal> map = new HashMap<>();
            map.put("收入", new BigDecimal("0.9"));
            map.put("支出", new BigDecimal("1"));
            Object result = OgnlTools.evaluate(expression, map);
            System.out.printf("%-10s %s%n", "Ognl:", result);
        }
        { // 除法
            String expression = "x/y";
            Map<String, BigDecimal> map = new HashMap<>();
            map.put("x", new BigDecimal("1"));
            map.put("y", new BigDecimal("3"));
            Object result = OgnlTools.evaluate(expression, 4, map);
            System.out.printf("%-10s %s%n", "除法:", result);
        }
        { // 复杂表达式: 速动比率=(流动资产-存货-预付账款)/流动负债
            String expression = "(流动资产-存货-预付账款)/流动负债";
            Map<String, BigDecimal> map = new HashMap<>();
            map.put("流动资产", new BigDecimal("1280"));
            map.put("存货", new BigDecimal("545.0"));
            map.put("预付账款", new BigDecimal("98.0"));
            map.put("流动负债", new BigDecimal("289.0"));
            Object result = OgnlTools.evaluate(expression, 4, map);
            System.out.printf("%-10s %s%n", "速动比率:", result);
        }
    }
}