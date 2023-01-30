package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * PathTools测试类
 *
 * @author zhaohuihua
 * @version 20230129
 */
@Test
public class PathToolsTest {

    @Test
    public void getClasspathRelativePath1() {
        String s1 = "jar:file:/E:/repository/com/gitee/qdbp/xxx-1.0.0.jar!/settings/sqls/xxx.properties";
        String r1 = PathTools.getClasspathRelativePath(s1);
        Assert.assertEquals(r1, "settings/sqls/xxx.properties");
    }

    @Test
    public void getClasspathRelativePath2() {
        String s1 = "file:/D:/qdbp/qdbp-jdbc/jdbc-core/target/classes/settings/sqls/xxx.properties";
        String r1 = PathTools.getClasspathRelativePath(s1);
        Assert.assertEquals(r1, "settings/sqls/xxx.properties");
    }

    @Test
    public void getJarRelativePath1() {
        String s1 = "jar:file:/E:/repository/com/gitee/qdbp/xxx-1.0.0.jar!/settings/sqls/xxx.properties";
        String r1 = PathTools.getJarRelativePath(s1);
        Assert.assertEquals(r1, "xxx-1.0.0.jar!/settings/sqls/xxx.properties");
    }

    @Test
    public void getJarRelativePath2() {
        String s1 = "file:/D:/qdbp/qdbp-jdbc/jdbc-core/target/classes/settings/sqls/xxx.properties";
        String r1 = PathTools.getJarRelativePath(s1);
        Assert.assertEquals(r1, "classes/settings/sqls/xxx.properties");
    }
}
