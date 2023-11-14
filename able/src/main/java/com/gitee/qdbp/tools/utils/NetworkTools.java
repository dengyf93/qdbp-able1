package com.gitee.qdbp.tools.utils;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.StringWithAttrs;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.matches.WrapStringMatcher;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.files.PathTools;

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

    private static List<String> CACHED_LOCAL_IPV4_ADDRESSES;

    /** 获取本机IPv4地址 **/
    public static List<String> getLocalIpv4Addresses() {
        // 查找NetworkTools.yml配置
        Map<String, Object> yaml = findYamlMaps();
        // 是否启用缓存
        boolean cacheEnabled = MapTools.getValue(yaml, "cacheEnabled", true, boolean.class);
        if (cacheEnabled && CACHED_LOCAL_IPV4_ADDRESSES != null) {
            return CACHED_LOCAL_IPV4_ADDRESSES;
        }
        String hostIp = findHostIp(yaml);
        // 遍历本机的所有网络接口
        Enumeration<NetworkInterface> networks;
        try {
            networks = NetworkInterface.getNetworkInterfaces();
        } catch (SocketException e) {
            return new ArrayList<>();
        }
        // 忽略网卡的规则
        StringMatcher ignoreMatcher = findIgnoreRules(yaml);
        // 可达检测等待毫秒数
        int reachableWaitMillis = findReachableWaitMillis(yaml);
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
            if (ignoreMatcher != null && ignoreMatcher.matches(name)) {
                continue; // 忽略指定的网卡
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
                if (reachableWaitMillis > 0) {
                    // 检查是否可达
                    try {
                        if (!address.isReachable(reachableWaitMillis)) {
                            continue;
                        }
                    } catch (IOException e) {
                        continue;
                    }
                }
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
        // 将配置的hostIp放在最前面
        if (hostIp != null) {
            iplist.remove(hostIp);
            iplist.add(0, hostIp);
        }
        if (cacheEnabled) {
            // 缓存本机IP地址
            CACHED_LOCAL_IPV4_ADDRESSES = iplist;
        }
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

    private static Map<String, Object> findYamlMaps() {
        String configPath = "settings/global/NetworkTools.yml";
        KeyString resource = PathTools.scanTextResource(configPath);
        String path = resource.getKey();
        Map<String, String> roots = RuleTools.splitRuleKeyValues(resource.getValue()).asMap();
        String rootValue = roots.get("network-tools");
        if (VerifyTools.isBlank(rootValue)) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_NOT_FOUND)
                    .setDetails("network-tools config missing --> " + path);
        }
        List<StringWithAttrs> contents = RuleTools.splitRuleWithAttrs(rootValue);
        if (contents.isEmpty()) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("network-tools config error --> " + path);
        }
        Map<String, Object> maps = new LinkedHashMap<>();
        for (StringWithAttrs content : contents) {
            String name = StringTools.trimRight(content.getString(), ':', ' ');
            if (VerifyTools.isBlank(content.getAttrs())) {
                maps.put(name, null);
            } else {
                maps.putAll(content.getAttrs().asMap());
            }
        }
        return maps;
    }

    private static String findHostIp(Map<String, Object> yaml) {
        // 从NetworkTools.yml中获取hostIpKey(默认为host.ip)
        String hostKey = MapTools.getString(yaml, "hostIpKey");
        if (VerifyTools.isBlank(hostKey)) {
            return null;
        }
        // 从JVM环境变量中获取host.ip
        String hostIp = getSystemProperty(hostKey);
        if (VerifyTools.isBlank(hostIp)) {
            return null;
        }
        try {
            // host.ip可以配置IP或主机名, 转换为ip地址
            return InetAddress.getByName(hostIp).getHostAddress();
        } catch (UnknownHostException e) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR, e)
                    .setDetails(hostKey + "=" + hostIp);
        }
    }

    private static StringMatcher findIgnoreRules(Map<String, Object> yaml) {
        // 从NetworkTools.yml中获取ignoreKey(默认为network.ignore)
        String ignoreKey = MapTools.getString(yaml, "ignoreKey");
        if (VerifyTools.isBlank(ignoreKey)) {
            return null;
        }
        // 从JVM环境变量中获取network.ignore
        String configValue = getSystemProperty(ignoreKey);
        if (VerifyTools.isBlank(configValue)) {
            // 从NetworkTools.yml中获取ignoreNames
            configValue = MapTools.getString(yaml, "ignoreNames");
        }
        if (VerifyTools.isBlank(configValue)) {
            return null;
        }
        List<String> ignoreRules = StringTools.splits(configValue, ',');
        return WrapStringMatcher.parseMatchers(ignoreRules, StringMatcher.LogicType.OR, "contains");
    }

    private static int findReachableWaitMillis(Map<String, Object> yaml) {
        // 从NetworkTools.yml中获取reachableWaitKey(默认为network.reachable)
        String reachableWaitKey = MapTools.getString(yaml, "reachableWaitKey");
        if (VerifyTools.isBlank(reachableWaitKey)) {
            return 0;
        }
        // 从JVM环境变量中获取network.reachable
        String propValue = getSystemProperty(reachableWaitKey);
        if (VerifyTools.isBlank(propValue)) {
            try {
                return ConvertTools.toInteger(propValue);
            } catch (NumberFormatException e) {
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR, e)
                        .setDetails(reachableWaitKey + '=' + propValue);
            }
        } else {
            // 从NetworkTools.yml中获取reachableWaitMillis
            String configKey = "reachableWaitMillis";
            return MapTools.getValue(yaml, configKey, int.class);
        }
    }

    private static String getSystemProperty(String name) {
        // JVM环境变量, 可通过-D设置变量值
        String value = System.getProperty(name);
        // 系统环境变量
        return value != null ? value : System.getenv(name);
    }
}
