package com.gitee.qdbp.tools.utils;

import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.alibaba.fastjson.JSON;

@Test
public class ReflectToolsTest {

    @Test
    public void testGetDepthValue1() {
        String json = "{domain:{text:'baidu',url:'http://baidu.com'}}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "baidu", key);
        }
        {
            String key = "domain.name";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, null, key);
        }
        {
            String key = "domain.name || domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "baidu", key);
        }
    }

    @Test
    public void testGetDepthValue2() {
        String json =
                "[{domain:{text:'baidu',url:'http://baidu.com'}},{domain:{text:'bing',url:'http://cn.bing.com'}}]";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "[1].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "bing", key);
        }
        {
            String key = "[2].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, null, key);
        }
    }

    @Test
    public void testGetDepthValue3() {
        String json = "{data:[{domain:{text:'baidu',url:'http://baidu.com'}},"
                + "{domain:{text:'bing',url:'http://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "data[1].domain";
            Map<String, Object> domain = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + JsonTools.toLogString(domain));
            Assert.assertEquals(domain.get("text"), "bing", key + ".get('text')");
            Assert.assertEquals(domain.get("url"), "http://cn.bing.com", key + ".get('url')");
        }
        {
            String key = "data[2].domain";
            Map<String, Object> domain = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + JsonTools.toLogString(domain));
            Assert.assertEquals(domain, null, key);
        }
    }

    @Test
    public void testGetDepthValue4() {
        String json = "{data:[{domain:{text:'baidu',url:'http://baidu.com'}},"
                + "{domain:{text:'bing',url:'http://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "data[1].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "bing", key);
        }
        {
            String key = "data[1].domain.name";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, null, key);
        }
        {
            String key = "data[1].domain.name || data[1].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "bing", key);
        }
        {
            String key = ".data[1].domain.name";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, null, key);
        }
    }

    @Test
    public void testGetLastListIndex() {
        String json = "{data:[1,2,3,4,5,6]}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "data[0]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, new Integer(1), key);
        }
        {
            String key = "data[5]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, new Integer(6), key);
        }
        {
            String key = "data[-1]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, new Integer(6), key);
        }
        {
            String key = "data[-2]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, new Integer(5), key);
        }
        {
            String key = "data[-6]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, new Integer(1), key);
        }
        {
            String key = "data[+7]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, null, key);
        }
        {
            String key = "data[-7]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertEquals(result, null, key);
        }
    }

    @Test
    public void testContainsDepthFields1() {
        String json = "{data:[1,2,3,4,5,6]}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "data[0]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[5]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[-1]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[-2]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[-6]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[+7]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, false, key);
        }
        {
            String key = "data[-7]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, false, key);
        }
    }

    @Test
    public void testContainsDepthFields2() {
        String json = "{data:[{domain:{text:'baidu',url:'http://baidu.com'}},"
                + "{domain:{text:'bing',url:'http://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JSON.parse(json);
        {
            String key = "data[1].domain";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[2].domain";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, false, key);
        }
        {
            String key = "data[1].domain.name";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, false, key);
        }
        {
            String key = "data[1].domain.text";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
        {
            String key = "data[1].domain.name || data[1].domain.text";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertEquals(contains, true, key);
        }
    }
}
