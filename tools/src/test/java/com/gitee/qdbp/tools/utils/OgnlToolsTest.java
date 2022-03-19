package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.alibaba.fastjson.JSONObject;

@Test
public class OgnlToolsTest {

    @Test
    public void test() {
        Object n = OgnlTools.evaluate("20*30");
        System.out.println("20*30=" + n);
        Assert.assertEquals(n, 600);

        String s = "@com.gitee.qdbp.able.jdbc.model.LikeValue@valueOf('111').patternString";
        Object a = OgnlTools.evaluate(s);
        System.out.println(a);
        Assert.assertEquals(a, "111");

        Address home = new Address();
        home.setId("A0001");
        home.setName("Home");
        UserBean userBean = new UserBean();
        userBean.setAddress(home);
        Map<String, Object> map = new HashMap<>();
        map.put("userBean", userBean);

        String result1 = JsonTools.toLogString(map);
        System.out.println(result1);
        Map<String, Object> actual1 = JsonTools.beanToMap(map);
        Map<String, Object> expected1 = (JSONObject) JSONObject.parse("{userBean:{address:{id:\"A0001\",name:\"Home\"}}}");
        AssertTools.assertDeepEquals(actual1, expected1);
        OgnlTools.setValue(map, "userBean.address.details", "Beijing China");
        OgnlTools.setValue(map, "test.address.id", "A0009");
        OgnlTools.setValue(map, "test.address.details", "Nanjing China");
        String result2 = JsonTools.toLogString(map);
        System.out.println(result2);
        Map<String, Object> actual2 = JsonTools.beanToMap(map);
        Map<String, Object> expected2 = (JSONObject) JSONObject.parse(
                "{test:{address:{id:\"A0009\",details:\"Nanjing China\"}},userBean:{address:{details:\"Beijing China\",id:\"A0001\",name:\"Home\"}}}");
        AssertTools.assertDeepEquals(actual2, expected2);
    }

    protected static class Address {

        private String id;
        private String name;
        private String details;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }

    }

    protected static class UserBean {

        private String id;
        private String name;
        private Address address;
        private List<Address> addresses;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Address getAddress() {
            return address;
        }

        public void setAddress(Address address) {
            this.address = address;
        }

        public List<Address> getAddresses() {
            return addresses;
        }

        public void setAddresses(List<Address> addresses) {
            this.addresses = addresses;
        }

    }
}
