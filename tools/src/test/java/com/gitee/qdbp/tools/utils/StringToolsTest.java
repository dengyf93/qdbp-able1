package com.gitee.qdbp.tools.utils;

import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class StringToolsTest {

    @Test
    public void testStartsWith() {
        Assert.assertTrue(StringTools.startsWith("fail", "fail"));
        Assert.assertTrue(StringTools.startsWith("failed", "fail"));
        Assert.assertTrue(StringTools.startsWith("failCont", "fail"));

        Assert.assertTrue(StringTools.startsWord("fail", "fail"));
        Assert.assertFalse(StringTools.startsWord("failed", "fail"));
        Assert.assertTrue(StringTools.startsWord("failCont", "fail"));
    }

    @Test
    public void testEndsWith() {
        Assert.assertTrue(StringTools.endsWith("FileId", "FileId"));
        Assert.assertFalse(StringTools.endsWith("fileId", "FileId"));
        Assert.assertFalse(StringTools.endsWith("profileId", "FileId"));

        Assert.assertTrue(StringTools.endsWord("FileId", "FileId"));
        Assert.assertTrue(StringTools.endsWord("fileId", "FileId"));
        Assert.assertFalse(StringTools.endsWord("profileId", "FileId"));

        Assert.assertFalse(StringTools.endsWith("FileId", "fileId"));
        Assert.assertTrue(StringTools.endsWith("fileId", "fileId"));
        Assert.assertTrue(StringTools.endsWith("profileId", "fileId"));

        Assert.assertFalse(StringTools.endsWord("FileId", "fileId"));
        Assert.assertTrue(StringTools.endsWord("fileId", "fileId"));
        Assert.assertTrue(StringTools.endsWord("profileId", "fileId"));
    }

    @Test
    public void testIsAscii() {
        Assert.assertTrue(StringTools.isAscii("1234567890"));
        Assert.assertTrue(StringTools.isAscii("qwertyuiopasdfghjklzxcvbnm"));
        Assert.assertTrue(StringTools.isAscii("~!@#$%^&*()_+-=`[]\\{}|;':\",./<>?"));
        Assert.assertFalse(StringTools.isAscii("中"));
        Assert.assertFalse(StringTools.isAscii("。"));
    }

    @Test
    public void testIsNumber() {
        Assert.assertTrue(StringTools.isNumber("1"));
        Assert.assertTrue(StringTools.isNumber("1."));
        Assert.assertTrue(StringTools.isNumber(".1"));
        Assert.assertTrue(StringTools.isNumber("1.1"));
        Assert.assertTrue(StringTools.isNumber("+1.1"));
        Assert.assertTrue(StringTools.isNumber("-1.1"));
        Assert.assertTrue(StringTools.isNumber("+1,111.1111"));
        Assert.assertTrue(StringTools.isNumber("-1,111.1111"));
        Assert.assertTrue(StringTools.isNumber("+1,111,111.1111"));
        Assert.assertTrue(StringTools.isNumber("-1,111,111.1111"));
        Assert.assertTrue(StringTools.isNumber("+1 1111.1111"));
        Assert.assertTrue(StringTools.isNumber("-1 1111.1111"));
        Assert.assertTrue(StringTools.isNumber("+1 1111 1111.1111"));
        Assert.assertTrue(StringTools.isNumber("-1 1111 1111.1111"));
        Assert.assertTrue(StringTools.isNumber("9"));
        Assert.assertTrue(StringTools.isNumber("9."));
        Assert.assertTrue(StringTools.isNumber(".9"));
        Assert.assertTrue(StringTools.isNumber("9.9"));
        Assert.assertTrue(StringTools.isNumber("+9.9"));
        Assert.assertTrue(StringTools.isNumber("-9.9"));
        Assert.assertTrue(StringTools.isNumber("+9,999,999.9999"));
        Assert.assertTrue(StringTools.isNumber("-9,999,999.9999"));
        Assert.assertTrue(StringTools.isNumber("+9 9999.9999"));
        Assert.assertTrue(StringTools.isNumber("-9 9999.9999"));
        Assert.assertTrue(StringTools.isNumber("+9 9999 9999.9999"));
        Assert.assertTrue(StringTools.isNumber("-9 9999 9999.9999"));
        // 没有出现数字
        Assert.assertFalse(StringTools.isNumber("+"));
        Assert.assertFalse(StringTools.isNumber("-"));
        // 出现多个+-
        Assert.assertFalse(StringTools.isNumber("++1.1111"));
        Assert.assertFalse(StringTools.isNumber("+-1.1111"));
        Assert.assertFalse(StringTools.isNumber("--1.1111"));
        Assert.assertFalse(StringTools.isNumber("++9.9999"));
        Assert.assertFalse(StringTools.isNumber("+-9.9999"));
        Assert.assertFalse(StringTools.isNumber("--9.9999"));
        // 数字中间的+-号
        Assert.assertFalse(StringTools.isNumber("1,111+1.1111"));
        Assert.assertFalse(StringTools.isNumber("1,111-1.1111"));
        Assert.assertFalse(StringTools.isNumber("1,111-1.1111"));
        Assert.assertFalse(StringTools.isNumber("9,999+9.9999"));
        Assert.assertFalse(StringTools.isNumber("9,999-9.9999"));
        Assert.assertFalse(StringTools.isNumber("9,999-9.9999"));
        Assert.assertFalse(StringTools.isNumber("+1,111+1.1111"));
        Assert.assertFalse(StringTools.isNumber("+1,111-1.1111"));
        Assert.assertFalse(StringTools.isNumber("-1,111-1.1111"));
        Assert.assertFalse(StringTools.isNumber("+9,999+9.9999"));
        Assert.assertFalse(StringTools.isNumber("+9,999-9.9999"));
        Assert.assertFalse(StringTools.isNumber("-9,999-9.9999"));
        // 出现多个点
        Assert.assertFalse(StringTools.isNumber(".1."));
        Assert.assertFalse(StringTools.isNumber(".1.1"));
        Assert.assertFalse(StringTools.isNumber(".1.1."));
        Assert.assertFalse(StringTools.isNumber("1.1.1"));
        Assert.assertFalse(StringTools.isNumber(".9."));
        Assert.assertFalse(StringTools.isNumber(".9.9"));
        Assert.assertFalse(StringTools.isNumber(".9.9."));
        Assert.assertFalse(StringTools.isNumber("9.9.9"));
        // 点后面出现空格
        Assert.assertFalse(StringTools.isNumber("1. 1"));
        Assert.assertFalse(StringTools.isNumber("1111. 1"));
        Assert.assertFalse(StringTools.isNumber("1. 1111"));
        Assert.assertFalse(StringTools.isNumber("9. 9"));
        Assert.assertFalse(StringTools.isNumber("9999. 9"));
        Assert.assertFalse(StringTools.isNumber("9. 9999"));
        // 点后面出现逗号
        Assert.assertFalse(StringTools.isNumber("1.,1"));
        Assert.assertFalse(StringTools.isNumber("1111.,1"));
        Assert.assertFalse(StringTools.isNumber("1.,1111"));
        Assert.assertFalse(StringTools.isNumber("9.,9"));
        Assert.assertFalse(StringTools.isNumber("9999.,9"));
        Assert.assertFalse(StringTools.isNumber("9.,9999"));
        // 空格后出现空格
        Assert.assertFalse(StringTools.isNumber("1  1"));
        Assert.assertFalse(StringTools.isNumber("1111  1"));
        Assert.assertFalse(StringTools.isNumber("1  1111"));
        Assert.assertFalse(StringTools.isNumber("9  9"));
        Assert.assertFalse(StringTools.isNumber("9999  9"));
        Assert.assertFalse(StringTools.isNumber("9  9999"));
        // 空格后出现逗号
        Assert.assertFalse(StringTools.isNumber("1 ,1"));
        Assert.assertFalse(StringTools.isNumber("1111 ,1"));
        Assert.assertFalse(StringTools.isNumber("1 ,1111"));
        Assert.assertFalse(StringTools.isNumber("9 ,9"));
        Assert.assertFalse(StringTools.isNumber("9999 ,9"));
        Assert.assertFalse(StringTools.isNumber("9 ,9999"));
        // 空格后出现点
        Assert.assertFalse(StringTools.isNumber("1 .1"));
        Assert.assertFalse(StringTools.isNumber("1111 .1"));
        Assert.assertFalse(StringTools.isNumber("1 .1111"));
        Assert.assertFalse(StringTools.isNumber("9 .9"));
        Assert.assertFalse(StringTools.isNumber("9999 .9"));
        Assert.assertFalse(StringTools.isNumber("9 .9999"));
        // 数字前出现逗号
        Assert.assertFalse(StringTools.isNumber(",1.1111"));
        Assert.assertFalse(StringTools.isNumber(",9.9999"));
        // 最后出现逗号
        Assert.assertFalse(StringTools.isNumber("1.1111,"));
        Assert.assertFalse(StringTools.isNumber("9.9999,"));
        // 点后面出现逗号
        Assert.assertFalse(StringTools.isNumber("+1,111,111.111,1"));
        Assert.assertFalse(StringTools.isNumber("-1,111,111.111,1"));
        Assert.assertFalse(StringTools.isNumber("+9,999,999.999,9"));
        Assert.assertFalse(StringTools.isNumber("-9,999,999.999,9"));
        // 逗号后出现逗号
        Assert.assertFalse(StringTools.isNumber("1,,1"));
        Assert.assertFalse(StringTools.isNumber("1111,,1"));
        Assert.assertFalse(StringTools.isNumber("1,,1111"));
        Assert.assertFalse(StringTools.isNumber("9,,9"));
        Assert.assertFalse(StringTools.isNumber("9999,,9"));
        Assert.assertFalse(StringTools.isNumber("9,,9999"));
        // 逗号后出现空格
        Assert.assertFalse(StringTools.isNumber("1, 1"));
        Assert.assertFalse(StringTools.isNumber("1111, 1"));
        Assert.assertFalse(StringTools.isNumber("1, 1111"));
        Assert.assertFalse(StringTools.isNumber("9, 9"));
        Assert.assertFalse(StringTools.isNumber("9999, 9"));
        Assert.assertFalse(StringTools.isNumber("9, 9999"));
        // 逗号后出现点
        Assert.assertFalse(StringTools.isNumber("1,.1"));
        Assert.assertFalse(StringTools.isNumber("1111,.1"));
        Assert.assertFalse(StringTools.isNumber("1,.1111"));
        Assert.assertFalse(StringTools.isNumber("9,.9"));
        Assert.assertFalse(StringTools.isNumber("9999,.9"));
        Assert.assertFalse(StringTools.isNumber("9,.9999"));
    }
    
    public void testPrefixSuffix() {
        Assert.assertEquals(StringTools.getPrefixAtFirst("userName", '$'), "userName");
        Assert.assertNull(StringTools.getSuffixAtFirst("userName", '$'));

        Assert.assertEquals(StringTools.getPrefixAtFirst("userName$Equals", '$'), "userName");
        Assert.assertEquals(StringTools.getSuffixAtFirst("userName$Equals", '$'), "Equals");
        Assert.assertEquals(StringTools.getPrefixAtFirst("user$Name$Equals", '$'), "user");
        Assert.assertEquals(StringTools.getSuffixAtFirst("user$Name$Equals", '$'), "Name$Equals");

        Assert.assertEquals(StringTools.getPrefixAtLast("userName", '$'), "userName");
        Assert.assertNull(StringTools.getSuffixAtLast("userName", '$'));
        
        Assert.assertEquals(StringTools.getPrefixAtLast("userName$Equals", '$'), "userName");
        Assert.assertEquals(StringTools.getSuffixAtLast("userName$Equals", '$'), "Equals");
        Assert.assertEquals(StringTools.getPrefixAtLast("user$Name$Equals", '$'), "user$Name");
        Assert.assertEquals(StringTools.getSuffixAtLast("user$Name$Equals", '$'), "Equals");

        Assert.assertEquals(StringTools.getPrefixAtFirst("userName", "$$"), "userName");
        Assert.assertNull(StringTools.getSuffixAtFirst("userName", "$$"));

        Assert.assertEquals(StringTools.getPrefixAtFirst("userName$$Equals", "$$"), "userName");
        Assert.assertEquals(StringTools.getSuffixAtFirst("userName$$Equals", "$$"), "Equals");
        Assert.assertEquals(StringTools.getPrefixAtFirst("user$$Name$$Equals", "$$"), "user");
        Assert.assertEquals(StringTools.getSuffixAtFirst("user$$Name$$Equals", "$$"), "Name$$Equals");

        Assert.assertEquals(StringTools.getPrefixAtLast("userName", "$$"), "userName");
        Assert.assertNull(StringTools.getSuffixAtLast("userName", "$$"));

        Assert.assertEquals(StringTools.getPrefixAtLast("userName$$Equals", "$$"), "userName");
        Assert.assertEquals(StringTools.getSuffixAtLast("userName$$Equals", "$$"), "Equals");
        Assert.assertEquals(StringTools.getPrefixAtLast("user$$Name$$Equals", "$$"), "user$$Name");
        Assert.assertEquals(StringTools.getSuffixAtLast("user$$Name$$Equals", "$$"), "Equals");
    }

    public void testSplit() {
        {
            char[] delimiter = new char[] {'|'};
            testSplit("aa|bb|cc", false, delimiter, "aa", "bb", "cc");
            testSplit("aa|bb||cc", false, delimiter, "aa", "bb", "", "cc");
            testSplit("aa\\tbb||cc|\\\\dd", false, delimiter, "aa\\tbb", "", "cc", "\\\\dd");
            testSplit("aa\\|bb||cc|\\\\dd", false, delimiter, "aa\\", "bb", "", "cc", "\\\\dd");
        }
        {
            char[] delimiter = new char[] {'|'};
            testSplit("aa|bb|cc", true, delimiter, "aa", "bb", "cc");
            testSplit("aa|bb||cc", true, delimiter, "aa", "bb", "", "cc");
            testSplit("aa\\tbb||cc|\\\\dd", true, delimiter, "aa\\tbb", "", "cc", "\\dd");
            testSplit("aa\\|bb||cc|\\\\dd", true, delimiter, "aa|bb", "", "cc", "\\dd");
        }
        {
            char[] delimiter = new char[] {'|', '\t'};
            testSplit("aa\\tbb||cc|\\\\dd", false, delimiter, "aa\\tbb", "", "cc", "\\\\dd");
        }
        {
            char[] delimiter = new char[] {'|', '\t'};
            testSplit("aa\\tbb||cc|\\\\dd", true, delimiter, "aa\tbb", "", "cc", "\\dd");
        }
    }

    private void testSplit(String source, boolean escape, char[] delimiter, String... targets) {
        List<String> result = StringTools.splits(source, true, escape, delimiter);
        System.out.println("escape=" + escape);
        System.out.println(source);
        System.out.println(ConvertTools.joinToString(result, ", "));
        AssertTools.assertDeepEquals(result, Arrays.asList(targets));
        System.out.println("================");
    }
}
