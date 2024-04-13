package com.gitee.qdbp.tools.utils;

import org.testng.annotations.Test;

@Test
public class NetworkToolsTest {

    @Test
    public void getLocalIpv4Address() {
        System.out.println(NetworkTools.getLocalIpv4Address());
    }

    @Test
    public void getLocalIpv4Addresses() {
        System.out.println(NetworkTools.getLocalIpv4Addresses());
    }

    @Test
    public void getLocalHostName() {
        System.out.println(NetworkTools.getLocalHostName());
    }

    @Test
    public void getUserHostName() {
        System.out.println(NetworkTools.getUserHostName());
    }
}
