package com.gitee.qdbp.json.test;

import org.testng.annotations.Test;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * TestCase1ForJackson
 *
 * @author zhaohuihua
 * @version 20230129
 */
@Test
public class TestCase1ForJackson extends TestCase1 {
    @Test
    public void test0() {
        Package pkg = ObjectMapper.class.getPackage();
        System.out.println("jackson version: " + pkg.getImplementationVersion());
    }

    @Test
    public void test1() {
        super.test1();
    }

    @Test
    public void test2() {
        super.test2();
    }

    @Test
    public void test3() {
        super.test3();
    }

    @Test
    public void test4() {
        super.test4();
    }

    @Test
    public void test5() {
        super.test5();
    }

    @Test
    public void test6() {
        super.test6();
    }

    @Test
    public void test7() {
        super.test7();
    }
}
