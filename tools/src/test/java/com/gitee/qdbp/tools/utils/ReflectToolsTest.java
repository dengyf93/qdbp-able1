package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.model.entry.EntryItem;

@Test
public class ReflectToolsTest {

    @Test
    public void testGetDepthValue1() {
        String json = "{domain:{text:'baidu',url:'https://baidu.com'}}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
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
            Assert.assertNull(text, key);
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
                "[{domain:{text:'baidu',url:'https://baidu.com'}},{domain:{text:'bing',url:'https://cn.bing.com'}}]";
        System.out.println(json);
        Object object = JsonTools.parseAsMaps(json);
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
            Assert.assertNull(text, key);
        }
        {
            String key = "[-1].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "bing", key);
        }
        {
            String key = "[-2].domain.text";
            String text = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + text);
            Assert.assertEquals(text, "baidu", key);
        }
    }

    @Test
    public void testGetDepthValue3() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        {
            String key = "data[1].domain";
            Map<String, Object> domain = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + JsonTools.toLogString(domain));
            assert domain != null;
            Assert.assertEquals(domain.get("text"), "bing", key + ".get('text')");
            Assert.assertEquals(domain.get("url"), "https://cn.bing.com", key + ".get('url')");
        }
        {
            String key = "data[2].domain";
            Map<String, Object> domain = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + JsonTools.toLogString(domain));
            Assert.assertNull(domain, key);
        }
    }

    @Test
    public void testGetDepthValue4() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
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
            Assert.assertNull(text, key);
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
            Assert.assertNull(text, key);
        }
    }

    @Test
    public void testGetLastListIndex() {
        String json = "{data:[1,2,3,4,5,6]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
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
            Assert.assertNull(result, key);
        }
        {
            String key = "data[-7]";
            Integer result = ReflectTools.getDepthValue(object, key);
            System.out.println(key + " = " + result);
            Assert.assertNull(result, key);
        }
    }

    @Test
    public void testContainsDepthFields1() {
        String json = "{data:[1,2,3,4,5,6]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        {
            String key = "data[0]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[5]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[-1]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[-2]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[-6]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[+7]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertFalse(contains, key);
        }
        {
            String key = "data[-7]";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertFalse(contains, key);
        }
    }

    @Test
    public void testContainsDepthFields2() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        {
            String key = "data[1].domain";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[2].domain";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertFalse(contains, key);
        }
        {
            String key = "data[1].domain.name";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertFalse(contains, key);
        }
        {
            String key = "data[1].domain.text";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
        {
            String key = "data[1].domain.name || data[1].domain.text";
            boolean contains = ReflectTools.containsDepthFields(object, key);
            System.out.println(key + " contains: " + contains);
            Assert.assertTrue(contains, key);
        }
    }

    @Test
    public void testFindDepthValue11() {
        String json = "{domain:{text:'baidu',url:'https://baidu.com'}}";
        System.out.println(json);
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "baidu", key);
            // 设置值
            values.get(0).setValue("baidu2");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "baidu2", key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "domain.name";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "domain.name", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.name", key);
            Assert.assertEquals(values.get(0).getName(), "name", key);
            Assert.assertNull(values.get(0).getValue(), key);
            // 设置值
            values.get(0).setValue("baidu22");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "baidu22", key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "domain.name || domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "baidu", key);
            // 设置值
            values.get(0).setValue("baidu222");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "baidu222", key);
        }
    }

    @Test
    public void testFindDepthValue21() {
        String json =
                "[{domain:{text:'baidu',url:'https://baidu.com'}},{domain:{text:'bing',url:'https://cn.bing.com'}}]";
        System.out.println(json);
        {
            Object object = JsonTools.parseAsMaps(json);
            String key = "[1].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "[1].domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "bing", key);
            // 设置值
            values.get(0).setValue("bing2");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing2", key);
        }
        {
            Object object = JsonTools.parseAsMaps(json);
            String key = "[2].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 0, key + ".size");
        }
        {
            Object object = JsonTools.parseAsMaps(json);
            String key = "[-1].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "[-1].domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "bing", key);
            // 设置值
            values.get(0).setValue("bing22");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing22", key);
        }
        {
            Object object = JsonTools.parseAsMaps(json);
            String key = "[-2].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "[-2].domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "baidu", key);
            // 设置值
            values.get(0).setValue("baidu222");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "baidu222", key);
        }
    }

    @Test
    public void testFindDepthValue22() {
        String json =
                "[{domain:{text:'baidu',url:'https://baidu.com'}},{domain:{text:'bing',url:'https://cn.bing.com'}}]";
        System.out.println(json);
        Object object = JsonTools.parseAsMaps(json);
        String key = "domain.text";
        List<EntryItem> values = ReflectTools.findDepthValues(object, key);
        System.out.println(key + " = " + values);
        Assert.assertEquals(values.size(), 2, key + ".size");
        Assert.assertEquals(values.get(0).getKey(), "[0].domain.text", key);
        Assert.assertEquals(values.get(0).getFields(), "domain.text", key);
        Assert.assertEquals(values.get(0).getName(), "text", key);
        Assert.assertEquals(values.get(0).getValue(), "baidu", key);
        Assert.assertEquals(values.get(1).getKey(), "[1].domain.text", key);
        Assert.assertEquals(values.get(1).getFields(), "domain.text", key);
        Assert.assertEquals(values.get(1).getName(), "text", key);
        Assert.assertEquals(values.get(1).getValue(), "bing", key);
        // 设置值
        values.get(0).setValue("baidu2");
        values.get(1).setValue("bing2");
        List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
        Assert.assertEquals(values2.get(0).getValue(), "baidu2", key);
        Assert.assertEquals(values2.get(1).getValue(), "bing2", key);
    }

    @Test
    public void testFindDepthValue31() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        {
            String key = "data[1].domain";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            Object value = values.get(0).getValue();
            System.out.println(key + " = " + JsonTools.toLogString(value));
            Assert.assertEquals(values.get(0).getKey(), "data[1].domain", key);
            Assert.assertEquals(values.get(0).getFields(), "data.domain", key);
            Assert.assertEquals(values.get(0).getName(), "domain", key);
            Assert.assertNotNull(value);
            Assert.assertTrue(Map.class.isAssignableFrom(value.getClass()));
            Map<?, ?> domain = (Map<?, ?>) value;
            Assert.assertEquals(domain.get("text"), "bing", key + ".get('text')");
            Assert.assertEquals(domain.get("url"), "https://cn.bing.com", key + ".get('url')");
        }
        {
            String key = "data[2].domain";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + JsonTools.toLogString(values));
            Assert.assertEquals(values.size(), 0, key);
        }
    }

    @Test
    public void testFindDepthValue32() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        String key = "data.domain";
        List<EntryItem> values = ReflectTools.findDepthValues(object, key);
        Assert.assertEquals(values.size(), 2, key + ".size");

        String key1 = values.get(0).getKey();
        Object value1 = values.get(0).getValue();
        System.out.println(key1 + " = " + JsonTools.toLogString(value1));
        Assert.assertEquals(key1, "data[0].domain", key);
        Assert.assertEquals(values.get(0).getFields(), "data.domain", key);
        Assert.assertEquals(values.get(0).getName(), "domain", key);
        Assert.assertNotNull(value1);
        Assert.assertTrue(Map.class.isAssignableFrom(value1.getClass()));
        Map<?, ?> domain1 = (Map<?, ?>) value1;
        Assert.assertEquals(domain1.get("text"), "baidu", key + ".get('text')");
        Assert.assertEquals(domain1.get("url"), "https://baidu.com", key + ".get('url')");

        String key2 = values.get(1).getKey();
        Object value2 = values.get(1).getValue();
        System.out.println(key2 + " = " + JsonTools.toLogString(value2));
        Assert.assertEquals(key2, "data[1].domain", key);
        Assert.assertEquals(values.get(1).getFields(), "data.domain", key);
        Assert.assertEquals(values.get(1).getName(), "domain", key);
        Assert.assertNotNull(value2);
        Assert.assertTrue(Map.class.isAssignableFrom(value2.getClass()));
        Map<?, ?> domain2 = (Map<?, ?>) value2;
        Assert.assertEquals(domain2.get("text"), "bing", key + ".get('text')");
        Assert.assertEquals(domain2.get("url"), "https://cn.bing.com", key + ".get('url')");
    }

    @Test
    public void testFindDepthValue41() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com'}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com'}}]}";
        System.out.println(json);
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[1].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "data[1].domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "data.domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "bing", key);
            // 设置值
            values.get(0).setValue("bing2");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing2", key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[1].domain.name";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "data[1].domain.name", key);
            Assert.assertEquals(values.get(0).getFields(), "data.domain.name", key);
            Assert.assertEquals(values.get(0).getName(), "name", key);
            Assert.assertNull(values.get(0).getValue(), key);
            // 设置值
            values.get(0).setValue("bing22");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing22", key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[1].domain.name || data[1].domain.text";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "data[1].domain.text", key);
            Assert.assertEquals(values.get(0).getFields(), "data.domain.text", key);
            Assert.assertEquals(values.get(0).getName(), "text", key);
            Assert.assertEquals(values.get(0).getValue(), "bing", key);
            // 设置值
            values.get(0).setValue("bing222");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing222", key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = ".data[1].domain.name";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), "data[1].domain.name", key);
            Assert.assertEquals(values.get(0).getFields(), "data.domain.name", key);
            Assert.assertEquals(values.get(0).getName(), "name", key);
            Assert.assertNull(values.get(0).getValue(), key);
            // 设置值
            values.get(0).setValue("bing2222");
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), "bing2222", key);
        }
    }

    @Test
    public void testFindDepthValue51() {
        String json = "{data:[{domain:{text:'baidu',url:'https://baidu.com',address:[{city:'Guangzhou'},{city:'Nanjing'}]}},"
                + "{domain:{text:'bing',url:'https://cn.bing.com',address:[{city:'Beijing'},{city:'Shanghai'},{city:'Shenzhen'}]}}]}";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        String key = "data.domain.address.city";
        List<EntryItem> values = ReflectTools.findDepthValues(object, key);
        System.out.println(key + " = " + values);
        Assert.assertEquals(values.size(), 5, key + ".size");
        Assert.assertEquals(values.get(0).getKey(), "data[0].domain.address[0].city", key);
        Assert.assertEquals(values.get(0).getFields(), "data.domain.address.city", key);
        Assert.assertEquals(values.get(0).getName(), "city", key);
        Assert.assertEquals(values.get(0).getValue(), "Guangzhou", key);
        Assert.assertEquals(values.get(1).getKey(), "data[0].domain.address[1].city", key);
        Assert.assertEquals(values.get(1).getFields(), "data.domain.address.city", key);
        Assert.assertEquals(values.get(1).getName(), "city", key);
        Assert.assertEquals(values.get(1).getValue(), "Nanjing", key);
        Assert.assertEquals(values.get(2).getKey(), "data[1].domain.address[0].city", key);
        Assert.assertEquals(values.get(2).getFields(), "data.domain.address.city", key);
        Assert.assertEquals(values.get(2).getName(), "city", key);
        Assert.assertEquals(values.get(2).getValue(), "Beijing", key);
        Assert.assertEquals(values.get(3).getKey(), "data[1].domain.address[1].city", key);
        Assert.assertEquals(values.get(3).getFields(), "data.domain.address.city", key);
        Assert.assertEquals(values.get(3).getName(), "city", key);
        Assert.assertEquals(values.get(3).getValue(), "Shanghai", key);
        Assert.assertEquals(values.get(4).getKey(), "data[1].domain.address[2].city", key);
        Assert.assertEquals(values.get(4).getFields(), "data.domain.address.city", key);
        Assert.assertEquals(values.get(4).getName(), "city", key);
        Assert.assertEquals(values.get(4).getValue(), "Shenzhen", key);
        // 设置值
        values.get(0).setValue("Guangzhou2");
        values.get(1).setValue("Nanjing2");
        values.get(2).setValue("Beijing2");
        values.get(3).setValue("Shanghai2");
        values.get(4).setValue("Shenzhen2");
        List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
        Assert.assertEquals(values2.get(0).getValue(), "Guangzhou2", key);
        Assert.assertEquals(values2.get(1).getValue(), "Nanjing2", key);
        Assert.assertEquals(values2.get(2).getValue(), "Beijing2", key);
        Assert.assertEquals(values2.get(3).getValue(), "Shanghai2", key);
        Assert.assertEquals(values2.get(4).getValue(), "Shenzhen2", key);
    }

    @Test
    public void testFindDepthValue61() {
        String json = "{ data: [ { domain:{} }, { domain:null } ] }";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        String key = "data.domain.text";
        List<EntryItem> values = ReflectTools.findDepthValues(object, key);
        System.out.println(key + " = " + values);
        Assert.assertEquals(values.size(), 1, key + ".size");
        Assert.assertEquals(values.get(0).getKey(), "data[0].domain.text", key);
        Assert.assertEquals(values.get(0).getFields(), "data.domain.text", key);
        Assert.assertEquals(values.get(0).getName(), "text", key);
        Assert.assertNull(values.get(0).getValue(), key);
        // 设置值
        values.get(0).setValue("baidu2");
        List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
        Assert.assertEquals(values2.get(0).getValue(), "baidu2", key);
    }

    @Test
    public void testFindDepthValue62() {
        String json = "{ data: [] }";
        System.out.println(json);
        Object object = JsonTools.parseAsMap(json);
        String key = "data.domain.text";
        List<EntryItem> values = ReflectTools.findDepthValues(object, key);
        System.out.println(key + " = " + values);
        Assert.assertEquals(values.size(), 0, key + ".size");
    }

    @Test
    public void testFindLastListIndex11() {
        String json = "{data:[1,2,3,4,5,6]}";
        System.out.println(json);
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[0]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[5]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[5]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[-1]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-1]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[-2]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-2]", key);
            Assert.assertEquals(values.get(0).getValue(), 5, key);
            // 设置值
            values.get(0).setValue(55);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 55, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[-6]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-6]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[+7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[+7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[-7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
    }

    @Test
    public void testFindLastListIndex12() {
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[0]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[0]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[5]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[5]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[-1]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-1]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[-2]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-2]", key);
            Assert.assertEquals(values.get(0).getValue(), 5, key);
            // 设置值
            values.get(0).setValue(55);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 55, key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[-6]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-6]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[+7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[+7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
        {
            Map<String, Object> object = new HashMap<>();
            object.put("data", new int[] { 1,2,3,4,5,6 });
            String key = "data[-7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
    }

    @Test
    public void testFindLastListIndex21() {
        String json = "{data:[[1,2,3,4,5,6],[7,8,9,0]]}";
        System.out.println(json);
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "data", key);
            Object value = values.get(0).getValue();
            Assert.assertTrue(value instanceof List, key);
            Assert.assertEquals(((List<?>)value).size(), 2, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[0]", key);
            Object value = values.get(0).getValue();
            Assert.assertTrue(value instanceof List, key);
            Assert.assertEquals(((List<?>)value).size(), 6, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][0]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[0]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][5]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[5]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][-1]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-1]", key);
            Assert.assertEquals(values.get(0).getValue(), 6, key);
            // 设置值
            values.get(0).setValue(66);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 66, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][-2]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-2]", key);
            Assert.assertEquals(values.get(0).getValue(), 5, key);
            // 设置值
            values.get(0).setValue(55);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 55, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][-6]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-6]", key);
            Assert.assertEquals(values.get(0).getValue(), 1, key);
            // 设置值
            values.get(0).setValue(11);
            List<EntryItem> values2 = ReflectTools.findDepthValues(object, key);
            Assert.assertEquals(values2.get(0).getValue(), 11, key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][+7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[+7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
        {
            Object object = JsonTools.parseAsMap(json);
            String key = "data[0][-7]";
            List<EntryItem> values = ReflectTools.findDepthValues(object, key);
            System.out.println(key + " = " + values);
            Assert.assertEquals(values.size(), 1, key + ".size");
            Assert.assertEquals(values.get(0).getKey(), key, key);
            Assert.assertEquals(values.get(0).getFields(), "data", key);
            Assert.assertEquals(values.get(0).getName(), "[-7]", key);
            Assert.assertNull(values.get(0).getValue(), key);
        }
    }

    public static Map<String, Object> testMethod(Map<String, Object> map, List<String> list) {
        return null;
    }

    @Test
    public void testMethodLogSignature() {
        Method method = ReflectTools.findMethod(ReflectToolsTest.class, "testMethod", Map.class, List.class);
        String signature = ReflectTools.getMethodLogSignature(method);
        System.out.println(signature);
        Assert.assertEquals(signature, "ReflectToolsTest.testMethod(Map<String,Object>,List<String>)");
    }
}
