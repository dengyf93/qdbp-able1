package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;

public class OgnlToolsTest {

    public static void main(String[] args) {
        System.out.println("20*30=" + OgnlTools.evaluate("20*30"));
        


        String s = "@com.gitee.qdbp.able.jdbc.model.LikeValue@LikeValue('111').patternString";
        Object a = OgnlTools.evaluate(s);
        System.out.println(a);

        Address home = new Address();
        home.setId("A0001");
        home.setName("Home");
        UserBean userBean = new UserBean();
        userBean.setAddress(home);
        Map<String, Object> map = new HashMap<>();
        map.put("userBean", userBean);

        System.out.println(JSONObject.toJSONString(map));
        OgnlTools.setValue(map, "userBean.address.details", "Beijing China");
        OgnlTools.setValue(map, "test.address.id", "A0009");
        OgnlTools.setValue(map, "test.address.details", "Nanjing China");
        System.out.println(JSONObject.toJSONString(map));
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
