package com.gitee.qdbp.tools.utils;

import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class RuleToolsTest {

    @Test
    public void testResolveRelativePath() {
        String basePath = "a1.b1.c1";
        String fieldPath = "../b2";
        String realPath = RuleTools.resolveRelativePath(basePath, fieldPath);
        Assert.assertEquals(realPath, "a1.b2");
    }

    @Test
    public void testParseJsonLikeness() {
        // rule = { 1:男,2:女,else:未知 }
        // rule = { 1:男;2:女;else:未知 }
        // rule = { 01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年 }
        // rule = { '01,02,03,04,05,06':上半年, '07,08,09,10,11,12':下半年 }
        // rule = { 'null':'${xxxField}', 'else':'${yyyField}' }

        {
            String rule = "1:男,2:女,else:未知";
            String excepted = "{'1':'男','2':'女','else':'未知'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "1:男;2:女;else:未知";
            String excepted = "{'1':'男','2':'女','else':'未知'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "01,02,03,04,05,06:上半年; 07,08,09,10,11,12:下半年";
            String excepted = "{'01':'上半年','02':'上半年','03':'上半年','04':'上半年','05':'上半年','06':'上半年'," +
                    "'07':'下半年','08':'下半年','09':'下半年','10':'下半年','11':'下半年','12':'下半年'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "'01,02,03,04,05,06':上半年, '07,08,09,10,11,12':下半年";
            String excepted = "{'01':'上半年','02':'上半年','03':'上半年','04':'上半年','05':'上半年','06':'上半年'," +
                    "'07':'下半年','08':'下半年','09':'下半年','10':'下半年','11':'下半年','12':'下半年'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "01,02,03,04,05,06:上半年, 07,08,09,10,11,12:下半年";
            String excepted = "{'01':'上半年','02':'上半年','03':'上半年','04':'上半年','05':'上半年','06':'上半年'," +
                    "'07':'下半年','08':'下半年','09':'下半年','10':'下半年','11':'下半年','12':'下半年'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "'null':'${xxxField}', 'else':'${yyyField}'";
            String excepted = "{'null':'${xxxField}', 'else':'${yyyField}'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "'null':'${xxxField}'; 'else':'${yyyField}'";
            String excepted = "{'null':'${xxxField}', 'else':'${yyyField}'}";
            doParseJsonLikeness(rule, excepted);
        }
        {
            String rule = "'null':${xxxField}, 'else':${yyyField}";
            String excepted = "{'null':'${xxxField}', 'else':'${yyyField}'}";
            doParseJsonLikeness(rule, excepted);
        }
    }

    private void doParseJsonLikeness(String rule, String excepted) {
        Map<String, Object> map = JsonTools.parseAsMap(excepted);
        {
            Map<String, Object> json = RuleTools.parseJsonLikeness("test", rule);
            AssertTools.assertDeepEquals(json, map);
        }
        {
            Map<String, Object> json = RuleTools.parseJsonLikeness("test", "{" + rule + "}");
            AssertTools.assertDeepEquals(json, map);
        }
    }
}
