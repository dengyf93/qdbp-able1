package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class NamingToolsTest {

    @Test
    public void testToCamelString() {
        testToCamelString("user_name", "userName", false);
        testToCamelString("iuser_service", "iuserService", false);
        testToCamelString("i_user_service", "iUserService", false);
        testToCamelString("USER_name", "userName", false);
        testToCamelString("iUserSERVICE", "iUserService", false);
        testToCamelString("I_user_service", "iUserService", false);

        testToCamelString("user_name", "UserName", true);
        testToCamelString("iuser_service", "IuserService", true);
        testToCamelString("i_user_service", "IUserService", true);
        testToCamelString("USER_name", "UserName", true);
        testToCamelString("iUserSERVICE", "IUserService", true);
        testToCamelString("I_user_service", "IUserService", true);
    }

    private void testToCamelString(String source, String target, boolean startsWithUpperCase) {
        String actual = NamingTools.toCamelString(source, startsWithUpperCase);
        System.out.println("------------------");
        System.out.println("source: " + source);
        System.out.println("target: " + target);
        System.out.println("actual: " + actual);
        Assert.assertEquals(actual, target, source);
    }

    @Test
    public void testToUnderlineString() {
        testToUnderlineString("userName", "user_name");
        testToUnderlineString("SiteURL", "site_url");
        testToUnderlineString("IUserService", "iuser_service");
        testToUnderlineString("user$Name", "user$name");
        testToUnderlineString("user_Name", "user_name");
        testToUnderlineString("user name", "user_name");
        testToUnderlineString("md5String", "md5_string");
    }

    private void testToUnderlineString(String source, String target) {
        String actual = NamingTools.toUnderlineString(source);
        System.out.println("------------------");
        System.out.println("source: " + source);
        System.out.println("target: " + target);
        System.out.println("actual: " + actual);
        Assert.assertEquals(actual, target, source);
    }

}
