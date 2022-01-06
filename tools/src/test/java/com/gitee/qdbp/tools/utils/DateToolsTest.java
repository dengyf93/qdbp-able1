package com.gitee.qdbp.tools.utils;

import java.util.Calendar;
import java.util.Date;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class DateToolsTest {

    public static void main(String[] args) throws Exception {
        DateToolsTest test = new DateToolsTest();
        test.testParse();
        test.testCalculate();
        test.testTime();
    }

    @Test
    public void testParse() {
        String date = DateTools.toDateString(new Date());
        testParse16("2018年7月8日", "2018-07-08 00:00:00.000");
        testParse16("7月8日2018年", "2018-07-08 00:00:00.000");
        testParse16("8日7月2018年", "2018-07-08 00:00:00.000");
        testParse16("2018/0/0", "2017-11-30 00:00:00.000");
        testParse16("2018/0/8", "2017-12-08 00:00:00.000");
        testParse16("2018/7/8", "2018-07-08 00:00:00.000");
        testParse16("2018/7/20", "2018-07-20 00:00:00.000");
        testParse16("2018/12/24", "2018-12-24 00:00:00.000");
        testParse16("2016/2/29", "2016-02-29 00:00:00.000");
        testParse16("2018/2/29", "2018-03-01 00:00:00.000");
        testParse16("2018-0-8", "2017-12-08 00:00:00.000");
        testParse16("2018-7-8", "2018-07-08 00:00:00.000");
        testParse16("2018-7-20", "2018-07-20 00:00:00.000");
        testParse16("2018-12-24", "2018-12-24 00:00:00.000");
        testParse16("2016-2-29", "2016-02-29 00:00:00.000");
        testParse16("2018-2-29", "2018-03-01 00:00:00.000");
        testParse16("2018.0.8", "2017-12-08 00:00:00.000");
        testParse16("2018.7.8", "2018-07-08 00:00:00.000");
        testParse16("2018.7.20", "2018-07-20 00:00:00.000");
        testParse16("2018.12.24", "2018-12-24 00:00:00.000");
        testParse16("2016.2.29", "2016-02-29 00:00:00.000");
        testParse16("2018.2.29", "2018-03-01 00:00:00.000");
        testParse16("7/8/2018", "2018-07-08 00:00:00.000");
        testParse16("7/20/2018", "2018-07-20 00:00:00.000");
        testParse16("12/24/2018", "2018-12-24 00:00:00.000");
        testParse16("6/7/8", "2006-07-08 00:00:00.000");
        testParse16("0006/7/8", "0006-07-08 00:00:00.000");
        testParse16("7/8/0006", "0006-07-08 00:00:00.000");
        testParse16("0:0:0", date + " 00:00:00.000");
        testParse16("4:5:6", date + " 04:05:06.000");
        testParse16("20:30:40", date + " 20:30:40.000");
        testParse16("23:59:59", date + " 23:59:59.000");
        testParse16("4:5:6.999", date + " 04:05:06.999");
        testParse16("23:59:59.999999", date + " 23:59:59.999");
        testParse30("2018年7月8日20时30分40秒", "2018-07-08 20:30:40.000");
        testParse30("7月8日2018年4时5分6秒999毫秒", "2018-07-08 04:05:06.999");
        testParse30("7月8日2018年4时5分6秒999", "2018-07-08 04:05:06.999");
        testParse30("8日7月2018年23时59分59秒999999", "2018-07-08 23:59:59.999");
        testParse30("2018年7月8日 20:30:40", "2018-07-08 20:30:40.000");
        testParse30("7月8日2018年 4:5:6.999", "2018-07-08 04:05:06.999");
        testParse30("8日7月2018年 23:59:59.999999", "2018-07-08 23:59:59.999");
        testParse30("2018/7/8 20:30:40", "2018-07-08 20:30:40.000");
        testParse30("2018/7/8 4:5:6.999", "2018-07-08 04:05:06.999");
        testParse30("2018/7/8 23:59:59.999999", "2018-07-08 23:59:59.999");
        testParse30("2018/7/8 23:59:59.9", "2018-07-08 23:59:59.900"); // 是900毫秒, 不009毫秒
        testParse30("2018-7-8 20:30:40", "2018-07-08 20:30:40.000");
        testParse30("2018-7-8 4:5:6.999", "2018-07-08 04:05:06.999");
        testParse30("2018-7-8 23:59:59.999999", "2018-07-08 23:59:59.999");
        testParse30("2018-7-8 23:59:59.9", "2018-07-08 23:59:59.900"); // 是900毫秒, 不009毫秒
        testParse30("2018.7.8 20:30:40", "2018-07-08 20:30:40.000");
        testParse30("2018.7.8 4:5:6.999", "2018-07-08 04:05:06.999");
        testParse30("2018.7.8 23:59:59.999999", "2018-07-08 23:59:59.999");
        testParse30("2018.7.8 23:59:59.9", "2018-07-08 23:59:59.900"); // 是900毫秒, 不009毫秒
        testParse35("20101020152535450+0000", "2010-10-20 23:25:35.450"); // yyyyMMddHHmmssSSSZ
        testParse35("20101020152535450GMT+00:00", "2010-10-20 23:25:35.450"); // yyyyMMddHHmmssSSSZ
        testParse35("2010-10-20 15:25:35.450 +0000", "2010-10-20 23:25:35.450"); // yyyy-MM-dd HH:mm:ss.SSS Z
        testParse35("2010-10-20 15:25:35.450 GMT+00:00", "2010-10-20 23:25:35.450"); // yyyy-MM-dd HH:mm:ss.SSS Z
        testParse35("2010-10-20T15:25:35.450+00:00", "2010-10-20 23:25:35.450"); // yyyy-MM-dd'T'HH:mm:ss.SSSXXX
        testParse35("2010-10-20T15:25:35.450+0000", "2010-10-20 23:25:35.450"); // yyyy-MM-dd'T'HH:mm:ss.SSSXX
        testParse35("2010-10-20T15:25:35.450+00", "2010-10-20 23:25:35.450"); // yyyy-MM-dd'T'HH:mm:ss.SSSXX
        testParse35("Wed Oct 20 23:25:35 CST 2010", "2010-10-20 23:25:35.000"); // 带CST时区
        testParse35("Wed Oct 20 23:25:35 EST 2010", "2010-10-21 12:25:35.000"); // 带EST时区
        System.out.println("------------------");
        System.out.println();
    }

    private static void testParse(String string, String expected, int size) {
        Date date = DateTools.parse(string);
        String normative = DateTools.toNormativeString(date);
        System.out.println(StringTools.pad(string, ' ', false, size) + normative);
        Assert.assertEquals(normative, expected, "parse " + string);
    }

    private static void testParse16(String string, String expected) {
        testParse(string, expected, 16);
    }

    private static void testParse30(String string, String expected) {
        testParse(string, expected, 30);
    }

    private static void testParse35(String string, String expected) {
        testParse(string, expected, 35);
    }

    @Test
    public void testCalculate() {
        String date = "2016-03-01";
        testCalculate(date, "-1d", "2016-02-29 00:00:00.000");
        testCalculate(date, "-2M", "2016-01-01 00:00:00.000");
        testCalculate(date, "-3y", "2013-03-01 00:00:00.000");
        testCalculate(date, "+2d", "2016-03-03 00:00:00.000");
        testCalculate(date, "-2M+3d", "2016-01-04 00:00:00.000");
        System.out.println("------------------");
        System.out.println();
    }

    private static void testCalculate(String string, String expression, String expected) {
        Date date = DateTools.calculate(DateTools.parse(string), expression);
        String normative = DateTools.toNormativeString(date);
        System.out.println(string + ' ' + expression + " = " + normative);
        Assert.assertEquals(normative, expected, "calculate " + string + ' ' + expression);
    }

    @Test
    public void testTime() {
        testTime("2015-02-08 20:30:40.500");
        testTime("2016-02-08 20:30:40.500");
        testTime("2016-03-08 20:30:40.500");
        testTime("2016-04-08 20:30:40.500");
    }

    private static void testTime(String string) {
        System.out.println(string);
        System.out.println();
        Date date = DateTools.parse(string);
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.YEAR)));
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.MONDAY)));
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.DAY_OF_MONTH)));
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.HOUR_OF_DAY)));
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.MINUTE)));
        System.out.println(DateTools.toNormativeString(DateTools.toFirstTime(date, Calendar.SECOND)));

        System.out.println();
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.YEAR)));
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.MONDAY)));
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.DAY_OF_MONTH)));
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.HOUR_OF_DAY)));
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.MINUTE)));
        System.out.println(DateTools.toNormativeString(DateTools.toLastTime(date, Calendar.SECOND)));
        System.out.println("------------------");
        System.out.println();
    }
}
