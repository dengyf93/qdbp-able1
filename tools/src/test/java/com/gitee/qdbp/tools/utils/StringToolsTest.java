package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class StringToolsTest {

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
}
