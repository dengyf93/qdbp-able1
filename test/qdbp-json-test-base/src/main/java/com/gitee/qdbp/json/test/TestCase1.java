package com.gitee.qdbp.json.test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import com.gitee.qdbp.able.beans.KeyValue;
import com.gitee.qdbp.json.JsonFeature;
import com.gitee.qdbp.json.JsonService;
import com.gitee.qdbp.json.test.entity.Address;
import com.gitee.qdbp.json.test.entity.Child;
import com.gitee.qdbp.json.test.entity.Father;
import com.gitee.qdbp.json.test.entity.Gender;
import com.gitee.qdbp.tools.utils.AssertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * TestCase1
 *
 * @author zhaohuihua
 * @version 20230129
 */
public class TestCase1 {

    public void test1() {
        JsonService jsonService = JsonTools.findDefaultJsonService();
        Assert.assertNotNull(jsonService);
    }

    public void test2() {
        Father father = createTestData();

        {
            String jsonString = JsonTools.toJsonString(father, JsonFeature.serialization()
                    .setQuoteFieldNames(false).setUseSingleQuotes(true).setHandleCircularReference(false));
            System.out.println(jsonString);
        }
        {
            String jsonString = JsonTools.toJsonString(father, JsonFeature.serialization()
                    .setWriteNullNumberAsZero(true)
                    .setWriteNullBooleanAsFalse(true)
                    .setWriteNullStringAsEmpty(true)
                    .setWriteNullListAsEmpty(true)
                    .setWriteBigDecimalAsPlain(false)
                    .setQuoteFieldNames(false)
                    .setUseSingleQuotes(true)
                    .setHandleCircularReference(false));
            System.out.println(jsonString);
        }
    }

    private Father createTestData() {
        Address address = new Address();
        address.setDetails("address1");

        Father father = new Father();
        father.setName("father1");
        father.setGender(Gender.FEMALE);
        father.setAge(40);
        father.setHeight(170D);
        father.setWeight(new BigDecimal("6.217e+18"));
        father.addAddress(address);

        Child child1 = new Child();
        child1.setName("child1");
        // child1.setFather(father);
        child1.addAddress(address);
        Child child2 = new Child();
        child2.setName("child2");
        // child2.setFather(father);
        child2.addAddress(address);
        father.addChild(child1);
        father.addChild(child2);
        return father;
    }

    public void test3() {
        String jsonString = "{addresses:[{details:'address1'}],age:40,children:[{addresses:[{details:'address1'}],name:'child1'},{addresses:[{details:'address1'}],name:'child2'}],gender:'FEMALE',height:170,name:'father1',weight:75}";
        Father father = JsonTools.parseAsObject(jsonString, Father.class);
        Assert.assertNotNull(father);
        Assert.assertEquals(father.getChildren().size(), 2);
    }

    public void test4() {
        String jsonString = "[{addresses:[{details:'address1'}],name:'child1'},{addresses:[{details:'address1'}],name:'child2'}]";
        List<Child> children = JsonTools.parseAsObjects(jsonString, Child.class);
        Assert.assertNotNull(children);
        Assert.assertEquals(children.size(), 2);
        Assert.assertEquals(children.get(0).getClass(), Child.class);
    }

    @SuppressWarnings("deprecation")
    public void test5() {
        Father father = createTestData();
        Map<String, Object> map = JsonTools.beanToMap(father);
        Object children = map.get("children");
        Assert.assertTrue(Collection.class.isAssignableFrom(children.getClass()));
        List<Child> children1 = MapTools.getList(map, "children", Child.class);
        Assert.assertEquals(children1.size(), 2);
        Assert.assertEquals(JsonTools.getMapString(map, "name"), "father1");

        Father newer = JsonTools.mapToBean(map, Father.class);
        Assert.assertEquals(newer.getName(), "father1");
        Assert.assertEquals(newer.getChildren().size(), 2);
        Assert.assertEquals(newer.getChildren().get(0).getClass(), Child.class);
    }

    public void test6() {
        int n1 = JsonTools.convert(null, int.class);
        Assert.assertEquals(n1, 0);
    }

    public void test7() {
        Method method = ReflectTools.findMethod(ResultType.class, "test");
        Type returnType = method.getGenericReturnType();
        KeyValue<Integer> item = new KeyValue<>("A001", 10001);
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("1", item);

        String jsonString = JsonTools.toJsonString(source);
        System.out.println(jsonString);
        Map<Integer, KeyValue<Long>> result = JsonTools.parseAsObject(jsonString, returnType);

        AssertTools.assertDeepEquals(result.keySet(), Collections.singleton(1));
        KeyValue<Long> object = result.get(1);
        Assert.assertEquals(object.getClass(), KeyValue.class);
        Assert.assertEquals(object.getValue().getClass(), Long.class);
    }

    public static class ResultType {

        public Map<Integer, KeyValue<Long>> test() {
            return null;
        }
    }
}
