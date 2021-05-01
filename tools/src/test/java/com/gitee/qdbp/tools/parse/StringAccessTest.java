package com.gitee.qdbp.tools.parse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.AssertTools;

@Test
public class StringAccessTest {

    @Test
    public void testParseMethodParams() {
        // user.name, 'xxx', 'xxx,yyy', [ 'aaa', 'bbb' ]
        // user.name+', hello!', 'Hello '+user.name+', welcome!'
        // 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)'
        // Math.round(user.height), Math.round( Math.abs(user.height) )
        // StringTools.removeChars('8,000.00(元)', ',')
        // {'a':'1','b':'2'}, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }

        // @formatter:off
        testParseMethodParams(" () ", new String[0]);
        testParseMethodParams(" ( ) ", new String[0]);
        testParseMethodParams(" ( user.name , 'xxx' , 'xxx,yyy' ) ",
            "user.name", "'xxx'", "'xxx,yyy'");
        testParseMethodParams(" ( user.name , 'xxx' , 'xxx,yyy', [ 'aaa', 'bbb' ] ) ",
            "user.name", "'xxx'", "'xxx,yyy'", "[ 'aaa', 'bbb' ]");
        testParseMethodParams(" ( user.name + ', hello!', 'Hello ' + user.name + ', welcome!' ) ",
            "user.name+', hello!'", "'Hello '+user.name+', welcome!'");
        testParseMethodParams(" ( 'Let\\'s go', \"Let's go\", '8,000.00', '8,000.00(元)' ) ",
            "'Let\\'s go'", "\"Let's go\"", "'8,000.00'", "'8,000.00(元)'");
        testParseMethodParams(" ( Math.round(user.height), Math.round( Math.abs(user.height) ) ) ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )");
        testParseMethodParams(" ( StringTools.removeChars('8,000.00(元)', ',') ) ",
            "StringTools.removeChars('8,000.00(元)', ',')");
        testParseMethodParams(" ( Math.round(user.height), Math.round( Math.abs(user.height) ), removeChars('8,000.00(元)', ',') ) ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "removeChars('8,000.00(元)', ',')");
        testParseMethodParams(" ( {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } ) ",
            "{'a':'1','b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");
        // @formatter:on
    }

    private void testParseMethodParams(String source, String... expected) {
        StringAccess sa = new StringAccess(source, 0);
        List<String> uiterms = new ArrayList<>();
        while (sa.isReadable()) {
            String uiterm = sa.skipWhitespace().readUniterm(' ');
            if (uiterm == null) {
                break;
            } else {
                uiterms.add(uiterm);
            }
        }
        AssertTools.assertDeepEquals(uiterms, Arrays.asList(expected));
        System.out.println("------------------------------");
        System.out.println(source);
        for (String item : uiterms) {
            System.out.println("\t" + item);
        }
    }
}
