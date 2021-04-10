package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class StringToolsTest {

    @Test
    public void testIsAscii() {
        Assert.assertEquals(StringTools.isAscii("1234567890"), true);
        Assert.assertEquals(StringTools.isAscii("qwertyuiopasdfghjklzxcvbnm"), true);
        Assert.assertEquals(StringTools.isAscii("~!@#$%^&*()_+-=`[]\\{}|;':\",./<>?"), true);
        Assert.assertEquals(StringTools.isAscii("中"), false);
        Assert.assertEquals(StringTools.isAscii("。"), false);
    }

    @Test
    public void testIsNumber() {
        Assert.assertEquals(StringTools.isNumber("1"), true);
        Assert.assertEquals(StringTools.isNumber("1."), true);
        Assert.assertEquals(StringTools.isNumber(".1"), true);
        Assert.assertEquals(StringTools.isNumber("1.1"), true);
        Assert.assertEquals(StringTools.isNumber("+1.1"), true);
        Assert.assertEquals(StringTools.isNumber("-1.1"), true);
        Assert.assertEquals(StringTools.isNumber("+1,111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("-1,111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("+1,111,111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("-1,111,111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("+1 1111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("-1 1111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("+1 1111 1111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("-1 1111 1111.1111"), true);
        Assert.assertEquals(StringTools.isNumber("9"), true);
        Assert.assertEquals(StringTools.isNumber("9."), true);
        Assert.assertEquals(StringTools.isNumber(".9"), true);
        Assert.assertEquals(StringTools.isNumber("9.9"), true);
        Assert.assertEquals(StringTools.isNumber("+9.9"), true);
        Assert.assertEquals(StringTools.isNumber("-9.9"), true);
        Assert.assertEquals(StringTools.isNumber("+9,999,999.9999"), true);
        Assert.assertEquals(StringTools.isNumber("-9,999,999.9999"), true);
        Assert.assertEquals(StringTools.isNumber("+9 9999.9999"), true);
        Assert.assertEquals(StringTools.isNumber("-9 9999.9999"), true);
        Assert.assertEquals(StringTools.isNumber("+9 9999 9999.9999"), true);
        Assert.assertEquals(StringTools.isNumber("-9 9999 9999.9999"), true);
        // 没有出现数字
        Assert.assertEquals(StringTools.isNumber("+"), false);
        Assert.assertEquals(StringTools.isNumber("-"), false);
        // 出现多个+-
        Assert.assertEquals(StringTools.isNumber("++1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("+-1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("--1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("++9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("+-9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("--9.9999"), false);
        // 数字中间的+-号
        Assert.assertEquals(StringTools.isNumber("1,111+1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("1,111-1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("1,111-1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("9,999+9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("9,999-9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("9,999-9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("+1,111+1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("+1,111-1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("-1,111-1.1111"), false);
        Assert.assertEquals(StringTools.isNumber("+9,999+9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("+9,999-9.9999"), false);
        Assert.assertEquals(StringTools.isNumber("-9,999-9.9999"), false);
        // 出现多个点
        Assert.assertEquals(StringTools.isNumber(".1."), false);
        Assert.assertEquals(StringTools.isNumber(".1.1"), false);
        Assert.assertEquals(StringTools.isNumber(".1.1."), false);
        Assert.assertEquals(StringTools.isNumber("1.1.1"), false);
        Assert.assertEquals(StringTools.isNumber(".9."), false);
        Assert.assertEquals(StringTools.isNumber(".9.9"), false);
        Assert.assertEquals(StringTools.isNumber(".9.9."), false);
        Assert.assertEquals(StringTools.isNumber("9.9.9"), false);
        // 点后面出现空格
        Assert.assertEquals(StringTools.isNumber("1. 1"), false);
        Assert.assertEquals(StringTools.isNumber("1111. 1"), false);
        Assert.assertEquals(StringTools.isNumber("1. 1111"), false);
        Assert.assertEquals(StringTools.isNumber("9. 9"), false);
        Assert.assertEquals(StringTools.isNumber("9999. 9"), false);
        Assert.assertEquals(StringTools.isNumber("9. 9999"), false);
        // 点后面出现逗号
        Assert.assertEquals(StringTools.isNumber("1.,1"), false);
        Assert.assertEquals(StringTools.isNumber("1111.,1"), false);
        Assert.assertEquals(StringTools.isNumber("1.,1111"), false);
        Assert.assertEquals(StringTools.isNumber("9.,9"), false);
        Assert.assertEquals(StringTools.isNumber("9999.,9"), false);
        Assert.assertEquals(StringTools.isNumber("9.,9999"), false);
        // 空格后出现空格
        Assert.assertEquals(StringTools.isNumber("1  1"), false);
        Assert.assertEquals(StringTools.isNumber("1111  1"), false);
        Assert.assertEquals(StringTools.isNumber("1  1111"), false);
        Assert.assertEquals(StringTools.isNumber("9  9"), false);
        Assert.assertEquals(StringTools.isNumber("9999  9"), false);
        Assert.assertEquals(StringTools.isNumber("9  9999"), false);
        // 空格后出现逗号
        Assert.assertEquals(StringTools.isNumber("1 ,1"), false);
        Assert.assertEquals(StringTools.isNumber("1111 ,1"), false);
        Assert.assertEquals(StringTools.isNumber("1 ,1111"), false);
        Assert.assertEquals(StringTools.isNumber("9 ,9"), false);
        Assert.assertEquals(StringTools.isNumber("9999 ,9"), false);
        Assert.assertEquals(StringTools.isNumber("9 ,9999"), false);
        // 空格后出现点
        Assert.assertEquals(StringTools.isNumber("1 .1"), false);
        Assert.assertEquals(StringTools.isNumber("1111 .1"), false);
        Assert.assertEquals(StringTools.isNumber("1 .1111"), false);
        Assert.assertEquals(StringTools.isNumber("9 .9"), false);
        Assert.assertEquals(StringTools.isNumber("9999 .9"), false);
        Assert.assertEquals(StringTools.isNumber("9 .9999"), false);
        // 数字前出现逗号
        Assert.assertEquals(StringTools.isNumber(",1.1111"), false);
        Assert.assertEquals(StringTools.isNumber(",9.9999"), false);
        // 最后出现逗号
        Assert.assertEquals(StringTools.isNumber("1.1111,"), false);
        Assert.assertEquals(StringTools.isNumber("9.9999,"), false);
        // 点后面出现逗号
        Assert.assertEquals(StringTools.isNumber("+1,111,111.111,1"), false);
        Assert.assertEquals(StringTools.isNumber("-1,111,111.111,1"), false);
        Assert.assertEquals(StringTools.isNumber("+9,999,999.999,9"), false);
        Assert.assertEquals(StringTools.isNumber("-9,999,999.999,9"), false);
        // 逗号后出现逗号
        Assert.assertEquals(StringTools.isNumber("1,,1"), false);
        Assert.assertEquals(StringTools.isNumber("1111,,1"), false);
        Assert.assertEquals(StringTools.isNumber("1,,1111"), false);
        Assert.assertEquals(StringTools.isNumber("9,,9"), false);
        Assert.assertEquals(StringTools.isNumber("9999,,9"), false);
        Assert.assertEquals(StringTools.isNumber("9,,9999"), false);
        // 逗号后出现空格
        Assert.assertEquals(StringTools.isNumber("1, 1"), false);
        Assert.assertEquals(StringTools.isNumber("1111, 1"), false);
        Assert.assertEquals(StringTools.isNumber("1, 1111"), false);
        Assert.assertEquals(StringTools.isNumber("9, 9"), false);
        Assert.assertEquals(StringTools.isNumber("9999, 9"), false);
        Assert.assertEquals(StringTools.isNumber("9, 9999"), false);
        // 逗号后出现点
        Assert.assertEquals(StringTools.isNumber("1,.1"), false);
        Assert.assertEquals(StringTools.isNumber("1111,.1"), false);
        Assert.assertEquals(StringTools.isNumber("1,.1111"), false);
        Assert.assertEquals(StringTools.isNumber("9,.9"), false);
        Assert.assertEquals(StringTools.isNumber("9999,.9"), false);
        Assert.assertEquals(StringTools.isNumber("9,.9999"), false);
    }
}
