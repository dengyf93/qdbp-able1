package com.gitee.qdbp.tools.test;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 数据转换工具类
 *
 * @author zhaohuihua
 * @version 20230129
 */
@Test
public class ConvertToolsTest {

    @Test
    public void test1() {
        long value = ConvertTools.toLong("1024 * 1024");
        Assert.assertEquals(value, 1024 * 1024);
    }

    @Test
    public void test2() {
        long value = ConvertTools.toLong("10:20:30.456");
        Assert.assertEquals(value, 10*60*60*1000+20*60*1000+30*1000+456);
    }

    @Test
    public void test3() {
        long value = ConvertTools.toLong("16KB");
        Assert.assertEquals(value, 16*1024);
    }

    @Test
    public void test4() {
        long value = ConvertTools.toLong("1024");
        Assert.assertEquals(value, 1024);
    }

    @Test
    public void test5() {
        long value = ConvertTools.toLong("-1024");
        Assert.assertEquals(value, -1024);
    }

    @Test
    public void test6() {
        try {
            // Duration since jdk8
            Class.forName("java.time.Duration");

            long value = ConvertTools.toLong("PT15H");
            Assert.assertEquals(value, 15*60*60*1000);
        } catch (ClassNotFoundException ignore) {
            System.out.println("test6 skipped on jdk7 ......");
        }
    }

}
