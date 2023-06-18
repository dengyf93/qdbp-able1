package com.gitee.qdbp.tools.test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.YamlTools;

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

    @Test
    public void test7() {
        Map<Integer, Object> map = new LinkedHashMap<>();
        map.put(0, "A");
        map.put(1, "B");
        map.put(2, "C");
        {
            List<Object> objects = ConvertTools.parseList(map);
            Assert.assertEquals(objects.size(), 1);
            Assert.assertEquals(objects.get(0), map);
            System.out.println(objects);
        }
        {
            List<Object> objects = YamlTools.parseList(map);
            Assert.assertEquals(objects.size(), 3);
            Assert.assertEquals(objects.get(0), "A");
            System.out.println(objects);
        }
    }

    @Test
    public void test8() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("0", "A");
        map.put("1", "B");
        map.put("2", "C");
        {
            List<Object> objects = ConvertTools.parseList(map);
            Assert.assertEquals(objects.size(), 1);
            Assert.assertEquals(objects.get(0), map);
            System.out.println(objects);
        }
        {
            List<Object> objects = YamlTools.parseList(map);
            Assert.assertEquals(objects.size(), 3);
            Assert.assertEquals(objects.get(0), "A");
            System.out.println(objects);
        }
    }

    @Test
    public void test9() {
        Map<Integer, Object> map = new HashMap<>();
        map.put(0, "A");
        map.put(1, "B");
        map.put(2, "C");
        List<Object> objects = ConvertTools.parseList(map);
        Assert.assertEquals(objects.size(), 1);
        Assert.assertSame(objects.get(0), map);
        Assert.assertEquals(objects.get(0).getClass(), HashMap.class);
        System.out.println(objects);
    }
}
