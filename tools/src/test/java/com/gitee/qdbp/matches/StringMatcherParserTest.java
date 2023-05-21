package com.gitee.qdbp.matches;

import org.testng.annotations.Test;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.matches.WrapStringMatcher;

/**
 * StringMatcherParserTest
 *
 * @author zhaohuihua
 * @version 20220206
 */
@Test
public class StringMatcherParserTest {

    @Test
    public void test() {
        String rules = "中国货币网.{0,5}上海清算所网站(向.{0,10})?披露\n" +
                "上海清算所(网站)?.{0,5}中国货币网(向.{0,10})?披露\n" +
                "上海清算所(网站)?(向.{0,5})?披露\n" +
                "中国货币网(向.{0,10})?披露";
        StringMatcher matcher = WrapStringMatcher.parseMatchers(rules, StringMatcher.LogicType.OR, "regexp");
        System.out.println(matcher.toString());
    }
}
