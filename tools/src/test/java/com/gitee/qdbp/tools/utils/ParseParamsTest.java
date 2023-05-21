package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;
import org.testng.annotations.Test;

/**
 * 解析参数测试类
 *
 * @author zhaohuihua
 * @version 20220106
 */
@Test
public class ParseParamsTest {

    @Test
    public void testParseJsonLikeParams() {
        String s = "name:zhh; phone:139xxxx8888; code:&amp\\;aa&nbsp\\;bb&cc:dd;" +
                " contentType:application/json\\;charset=UTF-8";
        Map<String, String> expected = new HashMap<>();
        expected.put("name", "zhh");
        expected.put("phone", "139xxxx8888");
        expected.put("code", "&amp;aa&nbsp;bb&cc:dd");
        expected.put("contentType", "application/json;charset=UTF-8");
        Map<String, String> actual = MapTools.parseJsonLikeParams(s);
        System.out.println(actual);
        AssertTools.assertDeepEquals(actual, expected);
    }

    @Test
    public void testParseRequestParams() {
        String s = "name=zhh&phone=139xxxx8888&code=&amp;aa&nbsp;bb\\&cc=dd&contentType=application/json;charset=UTF-8";
        Map<String, String> expected = new HashMap<>();
        expected.put("name", "zhh");
        expected.put("phone", "139xxxx8888");
        expected.put("code", "&amp;aa&nbsp;bb&cc=dd");
        expected.put("contentType", "application/json;charset=UTF-8");
        Map<String, String> actual = MapTools.parseRequestParams(s);
        System.out.println(actual);
        AssertTools.assertDeepEquals(actual, expected);
    }
}
