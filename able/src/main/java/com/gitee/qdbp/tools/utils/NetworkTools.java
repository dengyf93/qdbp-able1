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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.beans.StringWithAttrs;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.jdbc.utils.SqlScriptTools;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.matches.StringMatcherParsers;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * 网络工具类
 *
 * @author zhaohuihua
 * @version 190908
 */
public class NetworkTools {

    private static Logger log;

    static {
        if (ClassTools.isPresent("org.slf4j.Logger")) {
            log = LoggerFactory.getLogger(SqlScriptTools.class);
        }
    }

    /** 静态工具类私有构造方法 **/
    private NetworkTools() {
    }

    /** 缓存本机主机名称 **/
    private static String CACHED_LOCAL_HOST_NAME;
    /** 缓存本机IPv4地址 **/
    private static List<String> CACHED_LOCAL_IPV4_ADDRESSES;

    /** 清理缓存 **/
    public void clearCache() {
        CACHED_LOCAL_HOST_NAME = null;
        CACHED_LOCAL_IPV4_ADDRESSES = null;
    }

    /** 获取本机主机名称 **/
    public static String getLocalHostName() {
        if (CACHED_LOCAL_HOST_NAME != null) {
            return CACHED_LOCAL_HOST_NAME;
        }
        String hostName;
        try {
            hostName = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            if (log != null) {
                log.warn("Failed to get localhost HostName", e);
            }
            return null;
        }
        // 查找NetworkTools.yml配置
        Map<String, Object> config = findYamlMaps();
        // 是否启用缓存
        boolean cacheEnabled = MapTools.getValue(config, "cacheEnabled", true, boolean.class);
        if (cacheEnabled) {
            // 缓存本机主机名称
            CACHED_LOCAL_HOST_NAME = hostName;
        }
        return hostName;
    }

    /** 获取本机用户和主机名称 **/
    public static String getUserHostName() {
        String userName = System.getProperty("user.name");
        String hostName = getLocalHostName();
        return StringTools.concat('@', userName, hostName);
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
        if (CACHED_LOCAL_IPV4_ADDRESSES != null) {
            return CACHED_LOCAL_IPV4_ADDRESSES;
        }
        // 查找NetworkTools.yml配置
        Map<String, Object> config = findYamlMaps();
        List<String> ips = doFindLocalIpv4Addresses(config);
        // 是否启用缓存
        boolean cacheEnabled = MapTools.getValue(config, "cacheEnabled", true, boolean.class);
        if (cacheEnabled) {
            // 缓存本机IP地址
            CACHED_LOCAL_IPV4_ADDRESSES = ips;
        }
        return ips;
    }

    /** 查找本机IPv4地址 **/
    private static List<String> doFindLocalIpv4Addresses(Map<String, Object> config) {
        // 通过配置指定的IP地址
        List<String> configIps = new ArrayList<>();
        String hostIp = findHostIp(config);
        if (VerifyTools.isNoneBlank(hostIp)) {
            configIps.add(hostIp);
        }
        // 遍历本机的所有网络接口
        Enumeration<NetworkInterface> networks;
        try {
            networks = NetworkInterface.getNetworkInterfaces();
        } catch (SocketException e) {
            if (log != null) {
                log.warn("Failed to get network interfaces", e);
            }
            return configIps;
        }

        // 忽略网卡的规则
        StringMatcher ignoreMatcher = findIgnoredInterfaceMatcher(config);
        // IP首选地址匹配规则
        StringMatcher preferredMatcher = findPreferredIpMatcher(config);
        // 可达检测等待毫秒数
        int reachableWaitMillis = findReachableWaitMillis(config);

        // 首选地址
        List<String> preferredIps = new ArrayList<>();
        // SiteLocalAddress
        List<String> siteIps = new ArrayList<>();
        // 其他地址
        List<String> backupIps = new ArrayList<>();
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
            String name = network.getDisplayName();
            if (ignoreMatcher != null && ignoreMatcher.matches(name.toLowerCase())) {
                if (log != null) {
                    log.debug("Ignoring network interface: {}", name);
                }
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
                String hostAddress = address.getHostAddress();
                if (reachableWaitMillis > 0) {
                    // 检查是否可达
                    try {
                        if (!address.isReachable(reachableWaitMillis)) {
                            if (log != null) {
                                log.debug("Ignoring unreachable address: {}", hostAddress);
                            }
                            continue;
                        }
                    } catch (IOException e) {
                        if (log != null) {
                            log.warn("Failed to check if {} is reachable({})", hostAddress, reachableWaitMillis, e);
                        }
                        continue;
                    }
                }
                if (preferredMatcher != null && preferredMatcher.matches(hostAddress)) {
                    preferredIps.add(hostAddress);
                } else if (address.isSiteLocalAddress()) { // 优先返回该地址
                    // 192.168.xxx.xxx属于private私有地址(SiteLocalAddress), 只能在本地局域网可见
                    // 公网地址一般都不会出现在网卡配置中, 都是通过映射访问的
                    siteIps.add(hostAddress);
                } else {
                    // 其他的作为备选地址
                    backupIps.add(address.getHostAddress());
                }
            }
        }
        Set<String> allIps = new LinkedHashSet<>();
        allIps.addAll(configIps);
        allIps.addAll(preferredIps);
        allIps.addAll(siteIps);
        allIps.addAll(backupIps);
        return new ArrayList<>(allIps);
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
        List<StringWithAttrs> contents = RuleTools.splitRuleWithAttrs(resource.getValue());
        if (contents.isEmpty() || !"network-tools".equals(contents.get(0).getString())) {
            return new LinkedHashMap<>();
        } else {
            return contents.get(0).getAttrs(true).asJson();
        }
    }

    private static String findHostIp(Map<String, Object> config) {
        String configKey = "hostIpKey";
        String propValue = doFindSystemPropertyValue(config, configKey, null);
        if (VerifyTools.isBlank(propValue)) {
            return null;
        }
        try {
            // host.ip可以配置IP或主机名, 转换为ip地址
            return InetAddress.getByName(propValue).getHostAddress();
        } catch (UnknownHostException e) {
            String hostKey = MapTools.getString(config, configKey);
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR, e)
                    .setDetails(hostKey + "=" + propValue);
        }
    }

    /** 获取网卡名称忽略规则 **/
    private static StringMatcher findIgnoredInterfaceMatcher(Map<String, Object> config) {
        String propValue = doFindSystemPropertyValue(config, "ignoreKey", "ignoreNames");
        return propValue == null ? null : StringMatcherParsers.simple().parseOrMatchers(propValue, "contains");
    }

    /** 获取IP首选地址匹配规则 **/
    private static StringMatcher findPreferredIpMatcher(Map<String, Object> config) {
        String propValue = doFindSystemPropertyValue(config, "hostPreferredKey", null);
        return propValue == null ? null : StringMatcherParsers.simple().parseOrMatchers(propValue, "starts");
    }

    /** 获取可达检测等待毫秒数 **/
    private static int findReachableWaitMillis(Map<String, Object> config) {
        String propValue = doFindSystemPropertyValue(config, "reachableWaitKey", "reachableWaitMillis");
        return propValue == null ? 0 : NumberTools.toInteger(propValue, 0);
    }

    /**
     * 查找System属性值<br>
     * 先从config中根据configKey获取propKey<br>
     * 再从JVM环境变量中根据propKey获取propValue<br>
     * 如果为空, 则从config中根据defaultKey获取configValue
     *
     * @param config 配置内容
     * @param configKey 配置KEY
     * @param defaultKey 默认配置KEY
     * @return 系统属性值
     */
    private static String doFindSystemPropertyValue(Map<String, Object> config, String configKey, String defaultKey) {
        // 先从NetworkTools.yml中根据configKey获取propKey
        String propKey = MapTools.getString(config, configKey);
        if (VerifyTools.isNotBlank(propKey)) {
            // 从JVM环境变量中根据propKey获取propValue
            List<String> propKeys = StringTools.splits(propKey);
            for (String key : propKeys) {
                String configValue = getSystemProperty(key);
                if (configValue != null) {
                    return configValue;
                }
            }
        }
        return defaultKey == null ? null : MapTools.getString(config, defaultKey);
    }

    private static String getSystemProperty(String name) {
        // JVM环境变量, 可通过-D设置变量值
        String value = System.getProperty(name);
        // 系统环境变量
        return value != null ? value : System.getenv(name);
    }
}
