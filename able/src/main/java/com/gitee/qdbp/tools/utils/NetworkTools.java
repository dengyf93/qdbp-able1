package com.gitee.qdbp.tools.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * 网络工具类
 *
 * @author zhaohuihua
 * @version 190908
 */
public class NetworkTools {

    /** 静态工具类私有构造方法 **/
    private NetworkTools() {
    }

    /** 获取本机主机名称 **/
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return null;
        }
    }

    /** 获取本机用户和主机名称 **/
    public static String getUserHostName() {
        String userName = System.getProperty("user.name");
        try {
            String hostName = InetAddress.getLocalHost().getHostName();
            return StringTools.concat('@', userName, hostName);
        } catch (UnknownHostException e) {
            return userName;
        }
    }

    /**
     * 获取本机IPv4地址
     *
     * @return 本机IP地址
     * @deprecated use {@link #getLocalIpv4Addresses()}
     */
    @Deprecated
    public static List<String> getLocalIpAddress() {
        return getLocalIpv4Addresses();
    }

    /** 获取本机IPv4地址 **/
    public static List<String> getLocalIpv4Addresses() {
        // 遍历本机的所有网络接口
        Enumeration<NetworkInterface> networks;
        try {
            networks = NetworkInterface.getNetworkInterfaces();
        } catch (SocketException e) {
            return new ArrayList<>();
        }
        List<String> iplist = new ArrayList<>();
        List<String> backup = new ArrayList<>();
        while (networks.hasMoreElements()) {
            NetworkInterface network = networks.nextElement();
            if (network.isVirtual()) {
                continue; // 忽略虚拟机的IP地址 (JDK8并没有作用)
            }
            try {
                if (network.isLoopback() || !network.isUp()) {
                    continue;
                }
            } catch (SocketException ignore) {
                continue;
            }
            String name = network.getDisplayName().toLowerCase();
            if (name.contains("virtual") || name.contains("veth") || name.contains("virbr")
                    || name.contains("docker")) {
                continue; // 忽略虚拟机的IP地址
            }
            // 遍历该网络接口绑定的IP地址
            Enumeration<InetAddress> addresses = network.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress address = addresses.nextElement();
                if (!(address instanceof Inet4Address)) {
                    continue; // 忽略非IPv4地址
                }
                if (address.isLoopbackAddress() || address.getHostAddress().startsWith("127")) {
                    continue; // 忽略127.0.0.1地址, 127.xxx.xxx.xxx属于loopback, 只有本机可见
                }
                // if (!address.isReachable(50)) {
                //     continue;
                // }
                if (address.isSiteLocalAddress()) { // 优先返回该地址
                    // 192.168.xxx.xxx属于private私有地址(SiteLocalAddress), 只能在本地局域网可见
                    // 公网地址一般都不会出现在网卡配置中, 都是通过映射访问的
                    iplist.add(address.getHostAddress());
                } else {
                    // 其他的作为备选地址
                    backup.add(address.getHostAddress());
                }
            }
        }
        iplist.addAll(backup);
        return iplist;
    }

    /** 尝试获取本机IP地址, 如果有多个将返回第1个, 如果获取失败将返回127.0.0.1 **/
    public static String getLocalIpv4Address() {
        List<String> list = getLocalIpv4Addresses();
        if (!list.isEmpty()) {
            return list.get(0);
        } else {
            try {
                return InetAddress.getLocalHost().getHostAddress();
            } catch (UnknownHostException e) {
                return "127.0.0.1";
            }
        }
    }
}
