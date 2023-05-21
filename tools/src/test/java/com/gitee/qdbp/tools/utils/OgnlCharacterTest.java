package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.able.exception.FormatException;

/**
 * OgnlCharapterTest
 *
 * @author zhaohuihua
 * @version 20220306
 */
public class OgnlCharacterTest {

    public static void main(String[] args) throws FormatException {
        System.out.println();
        Map<String, Object> map = new HashMap<>();
        map.put("char1", 'A');
        map.put("number1", (int) 'A');
        map.put("string1", "A");
        // 报错: Object result = OgnlTools.evaluate("string1==number1", map);
        Object result = OgnlTools.evaluate("string1.equals(number1)", map);
        System.out.println(result);
        Object result2 = OgnlTools.evaluate("number1==char1", map);
        System.out.println(result2);
        Object result3 = OgnlTools.evaluate("number1==string1", map);
        System.out.println(result3);
    }
}
