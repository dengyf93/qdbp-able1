package com.gitee.qdbp.tools.parse;

import java.util.Arrays;
import java.util.List;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 字段拆分测试类
 *
 * @author zhaohuihua
 * @version 20210411
 */
@Test
public class SplitFieldsTest {

    @Test
    public void testSplitFields() {
        // @formatter:off
        testSplitFields("[0][1][2]text", 
            new String[] { "0", "1", "2", "text" });
        testSplitFields("[0][1][2].text", 
            new String[] { "0", "1", "2", "text" });
        testSplitFields("data[[0]][1][2][]text", 
            new String[] { "data", "[0]", "1", "2", "", "text" });
        testSplitFields(".user.addresses[0].telphone", 
            new String[] { "", "user", "addresses", "0", "telphone" });
        testSplitFields("data[1].domain.text", 
            new String[] { "data", "1", "domain", "text" });
        testSplitFields("data..domain.text", 
            new String[] { "data", "", "domain", "text" });
        testSplitFields("data.''.domain.text", 
            new String[] { "data", "", "domain", "text" });
        testSplitFields("data.[1].domain.text", 
            new String[] { "data", "", "1", "domain", "text" });
        testSplitFields("'data[1].domain.text'", 
            new String[] { "data[1].domain.text" });
        testSplitFields("''data[1].domain.text'", 
            new String[] { "''data", "1", "domain", "text'" });
        testSplitFields("'data[1].domain.'text", 
            new String[] { "'data[1].domain.'text" });
        testSplitFields("'data[1].domain'.text", 
            new String[] { "data[1].domain", "text" });
        testSplitFields("''.data[1].domain'.text", 
            new String[] { "", "data", "1", "domain'", "text" });
        testSplitFields("[].data[1].domain.text", 
            new String[] { "", "data", "1", "domain", "text" });
        testSplitFields("[]].data[1].domain.text", 
            new String[] { "", "]", "data", "1", "domain", "text" });
        testSplitFields("[[].data[1].domain.text", 
            new String[] { "[[].data[1].domain.text" });
        testSplitFields("data[[1].domain.text", 
            new String[] { "data", "[[1].domain.text" });
        testSplitFields("data[\\[1].domain.text", 
            new String[] { "data", "[1", "domain", "text" });
        testSplitFields("[[]].data[1].domain.text", 
            new String[] { "[]", "data", "1", "domain", "text" });
        testSplitFields("[[ ]].data[1].domain.text", 
            new String[] { "[ ]", "data", "1", "domain", "text" });
        testSplitFields("[[']].data[1].domain.text", 
            new String[] { "[']", "data", "1", "domain", "text" });
        testSplitFields("data.'xx.yy'.domain.text", 
            new String[] { "data", "xx.yy", "domain", "text" });
        testSplitFields("data[xx.yy].domain.text", 
            new String[] { "data", "xx.yy", "domain", "text" });
        testSplitFields("data['xx.yy'].domain.text", 
            new String[] { "data", "xx.yy", "domain", "text" });
        testSplitFields("data [ [ xx.yy ] ] . domain . text", 
            new String[] { "data", "[ xx.yy ]", "domain", "text" });
        testSplitFields("data [ ' [xx.yy] ' ] . domain . text", 
            new String[] { "data", " [xx.yy] ", "domain", "text" });
        testSplitFields("data . let's go . domain . text", 
            new String[] { "data", "let's go", "domain", "text" });
        testSplitFields("data . let's go [ domain ] . text", 
            new String[] { "data", "let's go", "domain", "text" });
        testSplitFields("data . aa [bb] cc . 'do main' . text",
            new String[] { "data", "aa", "bb", "cc", "do main", "text" });
        testSplitFields("data . aa [bb] cc [ 'do main' ] . text",
            new String[] { "data", "aa", "bb", "cc", "do main", "text" });
        testSplitFields("data . 'aa [bb] cc' . 'do main' . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data . 'aa [bb] cc' [ 'do main' ] . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data . aa 'bb' 'cc' . 'do main' . text",
            new String[] { "data", "aa 'bb' 'cc'", "do main", "text" });
        testSplitFields("data . 'aa' 'bb' 'cc' . 'do main' . text",
            new String[] { "data", "'aa' 'bb' 'cc'", "do main", "text" });
        testSplitFields("data . 'aa' 'bb' 'cc' [ 'do main' ] . text",
            new String[] { "data", "'aa' 'bb' 'cc'", "do main", "text" });
        testSplitFields("data . 'aa' bb cc . 'do main' . text",
            new String[] { "data", "'aa' bb cc", "do main", "text" });
        testSplitFields("data . 'aa' bb cc [ 'do main' ] . text",
            new String[] { "data", "'aa' bb cc", "do main", "text" });
        testSplitFields("data [ let's go ] domain . text", 
            new String[] { "data", "let's go", "domain", "text" });
        testSplitFields("data [ let's go ] [ domain ] . text", 
            new String[] { "data", "let's go", "domain", "text" });
        testSplitFields("data [ aa [bb] cc ] 'do main' . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data [ aa [bb] cc ] [ 'do main' ] . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data [ 'aa [bb] cc' ] . 'do main' . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data [ 'aa [bb] cc' ] [ 'do main' ] . text",
            new String[] { "data", "aa [bb] cc", "do main", "text" });
        testSplitFields("data [ aa 'bb' 'cc' ] . 'do main' . text",
            new String[] { "data", "aa 'bb' 'cc'", "do main", "text" });
        testSplitFields("data [ 'aa' 'bb' 'cc' ] 'do main' . text",
            new String[] { "data", "'aa' 'bb' 'cc'", "do main", "text" });
        testSplitFields("data [ 'aa' 'bb' 'cc' ] [ 'do main' ] . text",
            new String[] { "data", "'aa' 'bb' 'cc'", "do main", "text" });
        testSplitFields("data [ 'aa' bb cc ] . 'do main' . text",
            new String[] { "data", "'aa' bb cc", "do main", "text" });
        testSplitFields("data [ 'aa' bb cc ] [ 'do main' ] . text",
            new String[] { "data", "'aa' bb cc", "do main", "text" });
        testSplitFields("data . 'aa' bb] . 'do main' . text", 
            new String[] { "data", "'aa' bb]", "do main", "text" });
        testSplitFields("data [ 'aa' bb\\] ] . 'do main' . text",
            new String[] { "data", "'aa' bb]", "do main", "text" });
        testSplitFields("data . aa bb cc [ 'do main' ] . text", 
            new String[] { "data", "aa bb cc", "do main", "text" });
        testSplitFields("data . 'aa bb cc' [ 'do main' ] . text",
            new String[] { "data", "aa bb cc", "do main", "text" });
        testSplitFields("data[ aa [ xx.yy ] ].domain.text", 
            new String[] { "data", "aa [ xx.yy ]", "domain", "text" });
        testSplitFields("data[ 'aa' [ xx.yy ] ].domain.text",
            new String[] { "data", "'aa' [ xx.yy ]", "domain", "text" });
        testSplitFields(".data[ . 'aa' [ xx.yy ] ].domain.text",
            new String[] { "", "data", ". 'aa' [ xx.yy ]", "domain", "text" });
        // @formatter:on
    }

    private static void testSplitFields(String source, String... expected) {
        List<String> results = StringParser.splitsFields(source);
        System.out.println("\"" + source + "\" --> " + ConvertTools.joinToString(results, "|"));
        AssertTools.assertDeepEquals(results, Arrays.asList(expected), "Fields: \"" + source + "\" ");
    }
}
