package com.gitee.qdbp.tools.utils;

import java.util.Arrays;
import java.util.List;
import org.testng.annotations.Test;

@Test
public class SplitFieldsTest {

    @Test
    public void testSplitFields() {
        testSplitFields("[0][1][2]text", "0", "1", "2", "text");
        testSplitFields("[0][1][2].text", "0", "1", "2", "text");
        testSplitFields("data[[0]][1][2][]text", "data", "[0]", "1", "2", "", "text");
        testSplitFields(".user.addresses[0].telphone", "", "user", "addresses", "0", "telphone");
        testSplitFields("data[1].domain.text", "data", "1", "domain", "text");
        testSplitFields("data..domain.text", "data", "", "domain", "text");
        testSplitFields("data.''.domain.text", "data", "", "domain", "text");
        testSplitFields("data.[1].domain.text", "data", "", "1", "domain", "text");
        testSplitFields("'data[1].domain.text'", "data[1].domain.text");
        testSplitFields("''data[1].domain.text'", "''data", "1", "domain", "text'");
        testSplitFields("'data[1].domain.'text", "'data[1].domain.'text");
        testSplitFields("'data[1].domain'.text", "data[1].domain", "text");
        testSplitFields("''.data[1].domain'.text", "", "data", "1", "domain'", "text");
        testSplitFields("[].data[1].domain.text", "", "data", "1", "domain", "text");
        testSplitFields("[]].data[1].domain.text", "", "]", "data", "1", "domain", "text");
        testSplitFields("[[].data[1].domain.text", "[[].data[1].domain.text");
        testSplitFields("data[[1].domain.text", "data", "[[1].domain.text");
        testSplitFields("data[\\[1].domain.text", "data", "[1", "domain", "text");
        testSplitFields("[[]].data[1].domain.text", "[]", "data", "1", "domain", "text");
        testSplitFields("[[ ]].data[1].domain.text", "[ ]", "data", "1", "domain", "text");
        testSplitFields("[[']].data[1].domain.text", "[']", "data", "1", "domain", "text");
        testSplitFields("data.'xx.yy'.domain.text", "data", "xx.yy", "domain", "text");
        testSplitFields("data[xx.yy].domain.text", "data", "xx.yy", "domain", "text");
        testSplitFields("data['xx.yy'].domain.text", "data", "xx.yy", "domain", "text");
        testSplitFields("data [ [ xx.yy ] ] . domain . text", "data", "[ xx.yy ]", "domain", "text");
        testSplitFields("data [ ' [xx.yy] ' ] . domain . text", "data", " [xx.yy] ", "domain", "text");
        testSplitFields("data . let's go . domain . text", "data", "let's go", "domain", "text");
        testSplitFields("data . let's go [ domain ] . text", "data", "let's go", "domain", "text");
        testSplitFields("data . aa [bb] cc . 'do main' . text", "data", "aa", "bb", "cc", "do main", "text");
        testSplitFields("data . aa [bb] cc [ 'do main' ] . text", "data", "aa", "bb", "cc", "do main", "text");
        testSplitFields("data . 'aa [bb] cc' . 'do main' . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data . 'aa [bb] cc' [ 'do main' ] . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data . aa 'bb' 'cc' . 'do main' . text", "data", "aa 'bb' 'cc'", "do main", "text");
        testSplitFields("data . 'aa' 'bb' 'cc' . 'do main' . text", "data", "'aa' 'bb' 'cc'", "do main", "text");
        testSplitFields("data . 'aa' 'bb' 'cc' [ 'do main' ] . text", "data", "'aa' 'bb' 'cc'", "do main", "text");
        testSplitFields("data . 'aa' bb cc . 'do main' . text", "data", "'aa' bb cc", "do main", "text");
        testSplitFields("data . 'aa' bb cc [ 'do main' ] . text", "data", "'aa' bb cc", "do main", "text");
        testSplitFields("data [ let's go ] domain . text", "data", "let's go", "domain", "text");
        testSplitFields("data [ let's go ] [ domain ] . text", "data", "let's go", "domain", "text");
        testSplitFields("data [ aa [bb] cc ] 'do main' . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data [ aa [bb] cc ] [ 'do main' ] . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data [ 'aa [bb] cc' ] . 'do main' . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data [ 'aa [bb] cc' ] [ 'do main' ] . text", "data", "aa [bb] cc", "do main", "text");
        testSplitFields("data [ aa 'bb' 'cc' ] . 'do main' . text", "data", "aa 'bb' 'cc'", "do main", "text");
        testSplitFields("data [ 'aa' 'bb' 'cc' ] 'do main' . text", "data", "'aa' 'bb' 'cc'", "do main", "text");
        testSplitFields("data [ 'aa' 'bb' 'cc' ] [ 'do main' ] . text", "data", "'aa' 'bb' 'cc'", "do main", "text");
        testSplitFields("data [ 'aa' bb cc ] . 'do main' . text", "data", "'aa' bb cc", "do main", "text");
        testSplitFields("data [ 'aa' bb cc ] [ 'do main' ] . text", "data", "'aa' bb cc", "do main", "text");
        testSplitFields("data . 'aa' bb] . 'do main' . text", "data", "'aa' bb]", "do main", "text");
        testSplitFields("data [ 'aa' bb\\] ] . 'do main' . text", "data", "'aa' bb]", "do main", "text");
        testSplitFields("data . aa bb cc [ 'do main' ] . text", "data", "aa bb cc", "do main", "text");
        testSplitFields("data . 'aa bb cc' [ 'do main' ] . text", "data", "aa bb cc", "do main", "text");
        testSplitFields("data[ aa [ xx.yy ] ].domain.text", "data", "aa [ xx.yy ]", "domain", "text");
        testSplitFields("data[ 'aa' [ xx.yy ] ].domain.text", "data", "'aa' [ xx.yy ]", "domain", "text");
        testSplitFields(".data[ . 'aa' [ xx.yy ] ].domain.text", "", "data", ". 'aa' [ xx.yy ]", "domain", "text");
    }

    private static void testSplitFields(String fields, String... array) {
        List<String> results = StringTools.splitsFields(fields);
        System.out.println("\"" + fields + "\" --> " + ConvertTools.joinToString(results, "|"));
        AssertTools.assertDeepEquals(results, Arrays.asList(array), "Fields: \"" + fields + "\" ");
    }
}
