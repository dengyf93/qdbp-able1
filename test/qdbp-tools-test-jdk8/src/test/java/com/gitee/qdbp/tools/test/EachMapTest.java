package com.gitee.qdbp.tools.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.map.walk.MapWalker;
import com.gitee.qdbp.able.model.entry.EachEntry;
import com.gitee.qdbp.tools.beans.MapPlus;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * 深度遍历Map测试
 *
 * @author zhaohuihua
 * @version 20230215
 */
@Test
public class EachMapTest {

    @Test
    public void test() {
        List<Map<String, Object>> addresses = new ArrayList<>();
        MapPlus address = new MapPlus();
        address.put("city", "nanjing");
        address.put("phones", Arrays.asList("1301112222", "13044445555"));
        addresses.add(address);

        MapPlus root = new MapPlus();
        root.put("entity.user.userName", "test1");
        root.put("entity.user.address", addresses);
        System.out.println(JsonTools.toLogString(root));
        Assert.assertEquals(root.size(), 1);
        Map<String, Object> entity = root.getSubMap("entity");
        System.out.println(entity.getClass());
        Assert.assertEquals(entity.getClass(), MapPlus.class);

        List<Map<String, Object>> list = root.getSubMaps("entity.user.address");
        System.out.println(list.getClass());
        Assert.assertEquals(list.size(), 1);
        Assert.assertSame(list, addresses);
        Map<String, Object> address1 = list.get(0);
        System.out.println(address1.getClass());
        Assert.assertEquals(address1.getClass(), MapPlus.class);
        Assert.assertSame(address1, address);

        System.out.println("-------------------------------");

        final Map<String, Object> result = new LinkedHashMap<>();
        MapTools.each(root, new MapWalker.EachInterceptor() {
            @Override
            public void intercept(EachEntry entry) {
                String fieldPath = entry.getKey();
                Object fieldValue = entry.getValue();
                if (fieldValue == null) {
                    result.put(fieldPath, null);
                } else if (ReflectTools.isPrimitive(fieldValue.getClass(), false)) {
                    result.put(fieldPath, fieldValue);
                }
            }
        });
        System.out.println(JsonTools.toLogString(result));
        Assert.assertTrue(result.containsKey("entity.user.userName"));
        Assert.assertTrue(result.containsKey("entity.user.address[0].city"));
        Assert.assertTrue(result.containsKey("entity.user.address[0].phones[0]"));
        Assert.assertTrue(result.containsKey("entity.user.address[0].phones[1]"));

        Assert.assertEquals(result.get("entity.user.userName"), "test1");
        Assert.assertEquals(result.get("entity.user.address[0].city"), "nanjing");
        Assert.assertEquals(result.get("entity.user.address[0].phones[0]"), "1301112222");
        Assert.assertEquals(result.get("entity.user.address[0].phones[1]"), "13044445555");

        System.out.println("-------------------------------");

        final Map<String, Object> aResult = new LinkedHashMap<>();
        MapTools.each(addresses, new MapWalker.EachInterceptor() {
            @Override
            public void intercept(EachEntry entry) {
                String fieldPath = entry.getKey();
                Object fieldValue = entry.getValue();
                if (fieldValue == null) {
                    aResult.put(fieldPath, null);
                } else if (ReflectTools.isPrimitive(fieldValue.getClass(), false)) {
                    aResult.put(fieldPath, fieldValue);
                }
            }
        });
        System.out.println(JsonTools.toLogString(aResult));
        Assert.assertTrue(aResult.containsKey("[0].city"));
        Assert.assertTrue(aResult.containsKey("[0].phones[0]"));
        Assert.assertTrue(aResult.containsKey("[0].phones[1]"));

        Assert.assertEquals(aResult.get("[0].city"), "nanjing");
        Assert.assertEquals(aResult.get("[0].phones[0]"), "1301112222");
        Assert.assertEquals(aResult.get("[0].phones[1]"), "13044445555");
    }
}
