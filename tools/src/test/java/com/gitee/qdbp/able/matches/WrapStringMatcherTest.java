package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.List;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.matches.StringMatcher.LogicType;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.StringTools;

@Test
public class WrapStringMatcherTest {

    private static final String[] sources = new String[] {
            "/home/files/202005/aaa.docx",
            "/home/files/202005/bbb.html",
            "/home/files/202005/aaa.docx.bak",
            "/home/files/temp/202005/aaa.docx",
            "/home/files/temp/202005/bbb.html",
            "/home/files/temp/202005/aaa.docx.bak"
    };

    @Test
    public void test1() {
        // 不在temp文件夹下的docx文件
        String rule1 = "contains!:/temp/";
        String rule2 = "ant:/**/*.docx";
        StringMatcher matcher = new WrapStringMatcher(LogicType.AND, rule1, rule2);
        List<Boolean> result = doMatches(matcher, sources);
        assertEquals(result, "1,0,0,0,0,0");
    }

    @Test
    public void test2() {
        // temp文件夹下的bak文件
        String rule1 = "contains:/temp/";
        String rule2 = "ant:/**/*.bak";
        StringMatcher matcher = new WrapStringMatcher(LogicType.AND, rule1, rule2);
        List<Boolean> result = doMatches(matcher, sources);
        assertEquals(result, "0,0,0,0,0,1");
    }

    @Test
    public void test3() {
        // temp文件或bak文件
        String rule1 = "contains:/temp/";
        String rule2 = "ant:/**/*.bak";
        StringMatcher matcher = new WrapStringMatcher(LogicType.OR, rule1, rule2);
        List<Boolean> result = doMatches(matcher, sources);
        assertEquals(result, "0,0,1,1,1,1");
    }

    private static void assertEquals(List<Boolean> actual, String expected) {
        List<Boolean> list = new ArrayList<>();
        List<String> strings = StringTools.splits(expected, ',');
        for (String item : strings) {
            if ("0".equals(item)) {
                list.add(false);
            } else {
                list.add(true);
            }
        }
        AssertTools.assertDeepEquals(actual, list);
    }

    private static List<Boolean> doMatches(StringMatcher matcher, String... strings) {
        System.out.println(matcher.toString());
        List<Boolean> result = new ArrayList<>();
        for (String string : strings) {
            boolean matches = matcher.matches(string);
            System.out.println(StringTools.pad(String.valueOf(matches), ' ', false, 8) + string);
            result.add(matches);
        }
        return result;
    }
}
