package com.gitee.qdbp.tools.parse;

import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.AssertTools;

@Test
public class StringAccessTest {

    @Test
    public void testReadUniterms1() {
        // @formatter:off
        testReadUniterms1(" user.name  'xxx'  'xxx,yyy' ",
            "user.name", "'xxx'", "'xxx,yyy'");
        testReadUniterms1(" user.name  'xxx'  'xxx,yyy'  [ 'aaa', 'bbb' ] ",
            "user.name", "'xxx'", "'xxx,yyy'", "[ 'aaa', 'bbb' ]");
        testReadUniterms1(" user.name+', hello!'  'Hello '+user.name+', welcome!' ",
            "user.name+', hello!'", "'Hello '+user.name+', welcome!'");
        testReadUniterms1(" 'Let\\'s go'  \"Let's go\"  '8,000.00'  '8,000.00(元)' ",
            "'Let\\'s go'", "\"Let's go\"", "'8,000.00'", "'8,000.00(元)'");
        testReadUniterms1(" Math.round(user.height)  Math.round( Math.abs(user.height) ) ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )");
        testReadUniterms1(" StringTools.removeChars('8,000.00(元)', ',') ",
            "StringTools.removeChars('8,000.00(元)', ',')");
        testReadUniterms1(" Math.round(user.height) Math.round( Math.abs(user.height) ) removeChars('8,000.00(元)', ',') ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "removeChars('8,000.00(元)', ',')");
        testReadUniterms1(" {'a':'1','b':'2'} { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1','b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");
        testReadUniterms1(" {'a':'1',\n'b':'2'} \r\n { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1',\n'b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");

        // 文本中有换行符: xxx,\nyyy
        errorReadUniterms1(" {'a':'1','b':'2'} { a:1, b:'xxx,\nyyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } ");
        // 缺少右括号}
        errorReadUniterms1(" {'a':'1','b':'2'} { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ]  \n\n");
        System.out.println("------------------------------");
        // @formatter:on
    }

    private void testReadUniterms1(String source, String... expected) {
        testReadUniterms(source, true, " \t\r\n", expected);
    }

    private void errorReadUniterms1(String source) {
        errorReadUniterms(source, true, " \t\r\n");
    }

    @Test
    public void testReadUniterms2() {
        // @formatter:off
        testReadUniterms2(" user.name  'xxx'  \n'xxx,yyy' ",
            "user.name", "'xxx'");
        testReadUniterms2(" user.name  'xxx'\n  'xxx,yyy' ",
            "user.name", "'xxx'");
        testReadUniterms2(" user.name  'xxx'  [ 'aaa', 'bbb' ]\n 'xxx,yyy' ",
            "user.name", "'xxx'", "[ 'aaa', 'bbb' ]");
        testReadUniterms2(" user.name+', hello!'  'Hello '+user.name+', welcome!\\n'\n 'xxx,yyy' ",
            "user.name+', hello!'", "'Hello '+user.name+', welcome!\\n'");
        testReadUniterms2(" 'Let\\'s go'  \"Let's go\"  '8,000.00'  '8,000.00(元)'\n 'xxx,yyy' ",
            "'Let\\'s go'", "\"Let's go\"", "'8,000.00'", "'8,000.00(元)'");
        testReadUniterms2(" Math.round(user.height)  Math.round( Math.abs(user.height) )\n 'xxx,yyy' ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )");
        testReadUniterms2(" StringTools.removeChars('8,000.00(元)', ',')\n 'xxx,yyy' ",
            "StringTools.removeChars('8,000.00(元)', ',')");
        testReadUniterms2(" Math.round(user.height) Math.round( Math.abs(user.height) ) removeChars('8,000.00(元)', ',')\n 'xxx,yyy' ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "removeChars('8,000.00(元)', ',')");
        testReadUniterms2(" {'a':'1','b':'2'} { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n 'xxx,yyy' ",
            "{'a':'1','b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");
        testReadUniterms2(" {'a':'1','b':'2'} \r\n { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1','b':'2'}");

        // 文本中有换行符: xxx,\nyyy
        errorReadUniterms2(" {'a':'1','b':'2'} { a:1, b:'xxx,\nyyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } ");
        // 缺少右括号}
        errorReadUniterms2(" {'a':'1','b':'2'} { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ]  \n\n");
        // Json中间有换行符
        errorReadUniterms2(" {'a':'1',\n'b':'2'} \r\n { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ");
        System.out.println("------------------------------");
        // @formatter:on
    }

    private void testReadUniterms2(String source, String... expected) {
        testReadUniterms(source, false, " \t", expected);
    }

    private void errorReadUniterms2(String source) {
        errorReadUniterms(source, false, " \t");
    }

    @Test
    public void testReadUniterms3() {
        // @formatter:off
        testReadUniterms3(" user.name, 'xxx' , 'xxx,yyy' ",
            "user.name", "'xxx'", "'xxx,yyy'");
        testReadUniterms3(" user.name, 'xxx' , 'xxx,yyy',   ",
            "user.name", "'xxx'", "'xxx,yyy'", "");
        testReadUniterms3(" user.name, 'xxx' , 'xxx,yyy' ,",
            "user.name", "'xxx'", "'xxx,yyy'", "");
        testReadUniterms3(" user.name  ,'xxx',  'xxx,yyy'  ,[ 'aaa', 'bbb' ] ",
            "user.name", "'xxx'", "'xxx,yyy'", "[ 'aaa', 'bbb' ]");
        testReadUniterms3(" user.name + ', hello!' , 'Hello '+user.name+', welcome!' ",
            "user.name + ', hello!'", "'Hello '+user.name+', welcome!'");
        testReadUniterms3(" 'Let\\'s go',  \"Let's go\"  ,'8,000.00' , '8,000.00(元)' ",
            "'Let\\'s go'", "\"Let's go\"", "'8,000.00'", "'8,000.00(元)'");
        testReadUniterms3(" Math.round(user.height),  Math.round( Math.abs(user.height) ), ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "");
        testReadUniterms3(" StringTools.removeChars('8,000.00(元)', ',') ,''",
            "StringTools.removeChars('8,000.00(元)', ',')", "''");
        testReadUniterms3(" Math.round(user.height), Math.round( Math.abs(user.height) ), removeChars('8,000.00(元)', ',') ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "removeChars('8,000.00(元)', ',')");
        testReadUniterms3(" {'a':'1','b':'2'}, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1','b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");
        testReadUniterms3(" {'a':'1',\n'b':'2'} \r\n, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1',\n'b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");

        // 第一个字符就是右括号]
        errorReadUniterms3("]");
        // 文本中有换行符: xxx,\nyyy
        errorReadUniterms3(" {'a':'1','b':'2'}, { a:1, b:'xxx,\nyyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } ");
        // 缺少右括号}
        errorReadUniterms3(" {'a':'1','b':'2'}, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ]  \n\n");
        System.out.println("------------------------------");
        // @formatter:on
    }

    private void testReadUniterms3(String source, String... expected) {
        testReadUniterms(source, true, ",", expected);
    }

    private void errorReadUniterms3(String source) {
        errorReadUniterms(source, true, ",");
    }

    @Test
    public void testReadUniterms4() {
        // @formatter:off
        testReadUniterms4(" user.name,  'xxx'  ,\n'xxx,yyy' ",
            "user.name", "'xxx'", "");
        testReadUniterms4(" user.name  ,'xxx'\n,  'xxx,yyy' ",
            "user.name", "'xxx'");
        testReadUniterms4(" user.name  ,'xxx',\n,  'xxx,yyy' ",
            "user.name", "'xxx'", "");
        testReadUniterms4(" user.name  ,'xxx', \n,  'xxx,yyy' ",
            "user.name", "'xxx'", "");
        testReadUniterms4(" user.name  ,'xxx' ,\n,  'xxx,yyy' ",
            "user.name", "'xxx'", "");
        testReadUniterms4(" user.name  ,'xxx',  [ 'aaa', 'bbb' ]\n 'xxx,yyy' ",
            "user.name", "'xxx'", "[ 'aaa', 'bbb' ]");
        testReadUniterms4(" user.name + ', hello!'  ,'Hello '+user.name+', welcome!\\n'\n 'xxx,yyy' ",
            "user.name + ', hello!'", "'Hello '+user.name+', welcome!\\n'");
        testReadUniterms4(" 'Let\\'s go',  \"Let's go\",  '8,000.00',  '8,000.00(元)'\n 'xxx,yyy' ",
            "'Let\\'s go'", "\"Let's go\"", "'8,000.00'", "'8,000.00(元)'");
        testReadUniterms4(" Math.round(user.height),  Math.round( Math.abs(user.height) )\n 'xxx,yyy' ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )");
        testReadUniterms4(" StringTools.removeChars('8,000.00(元)', ','),\n 'xxx,yyy' ",
            "StringTools.removeChars('8,000.00(元)', ',')", "");
        testReadUniterms4(" Math.round(user.height), Math.round( Math.abs(user.height) ), removeChars('8,000.00(元)', ',')\n 'xxx,yyy' ",
            "Math.round(user.height)", "Math.round( Math.abs(user.height) )", "removeChars('8,000.00(元)', ',')");
        testReadUniterms4(" {'a':'1','b':'2'}, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n 'xxx,yyy' ",
            "{'a':'1','b':'2'}", "{ a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] }");
        testReadUniterms4(" {'a':'1','b':'2'}, \r\n, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ",
            "{'a':'1','b':'2'}", "");

        // 文本中有换行符: xxx,\nyyy
        errorReadUniterms4(" {'a':'1','b':'2'}, { a:1, b:'xxx,\nyyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } ");
        // 缺少右括号}
        errorReadUniterms4(" {'a':'1','b':'2'}, { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ]  \n\n");
        // Json中间有换行符
        errorReadUniterms4(" {'a':'1',\n'b':'2'} \r\n { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } \r\n ");
        System.out.println("------------------------------");
        // @formatter:on
    }

    private void testReadUniterms4(String source, String... expected) {
        testReadUniterms(source, false, ",", expected);
    }

    private void errorReadUniterms4(String source) {
        errorReadUniterms(source, false, ",");
    }

    private void testReadUniterms(String source, boolean multiline, String separators, String... expected) {
        StringAccess sa = new StringAccess(source, 0, multiline);
        List<String> uiterms = sa.readUniterms(separators.toCharArray());
        System.out.println("------------------------------");
        System.out.println(source);
        System.out.println("------------------------------");
        if (uiterms != null) {
            for (String item : uiterms) {
                System.out.println("\t" + item);
            }
        }
        AssertTools.assertDeepEquals(uiterms, Arrays.asList(expected));
    }

    private void errorReadUniterms(String source, boolean multiline, String separators) {
        StringAccess sa = new StringAccess(source, 0, multiline);
        List<String> uiterms = sa.readUniterms(separators.toCharArray());
        System.out.println("------------------------------");
        System.out.println(source);
        System.out.println("------------------------------");
        System.out.println("\tresult expected is null!");
        if (uiterms != null) {
            for (String item : uiterms) {
                System.out.println("\t" + item);
            }
        }
        Assert.assertEquals(uiterms, null, source);
    }

    @Test
    public void testReadChars15() {
        StringAccess sa = new StringAccess("ABCDEFG");
        Assert.assertEquals(sa.readChars(2), "AB");
        Assert.assertEquals(sa.readChars(3), "CDE");
        Assert.assertEquals(sa.readChars(2), "FG");
        Assert.assertEquals(sa.readChars(3), null);
    }

    @Test
    public void testReadChars16() {
        StringAccess sa = new StringAccess("ABCABCDEFG");
        Assert.assertEquals(sa.readChars('A', 'B', 'C'), "ABCABC");
        Assert.assertEquals(sa.readChars('A', 'B', 'C'), null);
    }

    @Test
    public void testReadInBracket() {
        StringAccess sa = new StringAccess("calculate(1/(a+b))");
        Assert.assertEquals(sa.readWord(), "calculate");
        Assert.assertEquals(sa.readInBracket('(', ')'), "1/(a+b)");
    }
    
}
