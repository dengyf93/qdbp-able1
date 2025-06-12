package com.gitee.qdbp.tools.utils;

import java.io.File;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * YAML安全测试
 *
 * @author zhaohuihua
 * @version 20250612
 */
@Test
public class YamlSecureTest {

    /** 日志对象 **/
    private static final Logger log = LoggerFactory.getLogger(YamlSecureTest.class);

    @Test(expectedExceptions = Exception.class)
    public void testFileDeserializationBlock() {
        String maliciousYaml = "!!java.io.File ['/etc/passwd']";
        try {
            File file = YamlTools.parseAsObject(maliciousYaml, File.class);
            Assert.assertNotNull(file);
            System.out.println(file.getAbsolutePath());
        } catch (Exception e) {
            log.error("YamlTools.parseAsObject()", e);
            throw e;
        }
    }

    @Test(expectedExceptions = Exception.class)
    public void testFileMapDeserializationBlock() {
        try {
            String maliciousYaml = "file: !!java.io.File ['/etc/passwd']";
            // 应该抛出SecurityException
            Map<String, Object> map = YamlTools.parseAsMap(maliciousYaml);
            Assert.assertNotNull(map);
            File file = (File) map.get("file");
            Assert.assertNotNull(file);
            System.out.println(file.getAbsolutePath());
        } catch (Exception e) {
            log.error("YamlTools.parseAsMap()", e);
            throw e;
        }
    }

    @Test(expectedExceptions = Exception.class)
    public void testProcessBuilderBlock() {
        try {
            String maliciousYaml = "!!java.lang.ProcessBuilder [['calc.exe']]";
            // 应该抛出SecurityException
            ProcessBuilder processBuilder = YamlTools.parseAsObject(maliciousYaml, ProcessBuilder.class);
            Assert.assertNotNull(processBuilder);
        } catch (Exception e) {
            log.error("YamlTools.parseAsObject()", e);
            throw e;
        }
    }

    @Test
    public void testSafeYaml() {
        String safeYaml = "name: John\nage: 30";
        Map<String, Object> map = YamlTools.parseAsMap(safeYaml);
        Assert.assertEquals(map.get("name"), "John");
        Assert.assertEquals(map.get("age"), 30);
    }

    @Test
    public void testUserYaml() {
        String safeYaml = "name: John\nage: 30";
        User user = YamlTools.parseAsObject(safeYaml, User.class);
        Assert.assertNotNull(user);
        Assert.assertEquals(user.getName(), "John");
        Assert.assertEquals(user.getAge(), 30);
    }

    @Test
    public void testUsersYaml() {
        String safeYaml = "- name: John\n  age: 30\n- name: Susan\n  age: 28";
        List<User> users = YamlTools.parseAsObjects(safeYaml, User.class);
        Assert.assertNotNull(users);
        Assert.assertEquals(users.size(), 2);
        Assert.assertEquals(users.get(0).getName(), "John");
        Assert.assertEquals(users.get(0).getAge(), 30);
        Assert.assertEquals(users.get(1).getName(), "Susan");
        Assert.assertEquals(users.get(1).getAge(), 28);
    }

    @Test(expectedExceptions = Exception.class)
    public void testUserFileYaml() {
        String safeYaml = "- name: John\n  age: 30\n- name: Susan\n  age: 28\n  avatar: !!java.io.File ['/etc/passwd']";
        try {
            List<UserFile> users = YamlTools.parseAsObjects(safeYaml, UserFile.class);
            Assert.assertNotNull(users);
        } catch (Exception e) {
            log.error("YamlTools.parseAsObjects()", e);
            throw e;
        }
    }

    protected static class User {
        private String name;
        private int age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }

    protected static class UserFile extends User {
        private File avatar;

        public File getAvatar() {
            return avatar;
        }

        public void setAvatar(File avatar) {
            this.avatar = avatar;
        }
    }
}
