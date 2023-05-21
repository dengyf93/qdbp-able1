package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * JsonTest
 *
 * @author zhaohuihua
 * @version 20211209
 */
public class JsonTest {
    public static void main(String[] args) {
        Map<String, Object> data = new HashMap<>();
        data.put("accountCid", "201601251326023230619fe78f6220eb");
        data.put("registerApplyCid", "2016012920303240607176aec6733a32");
        data.put("status", "1");
        Map<String, Object> params = new HashMap<>();
        params.put("jsonData", data);
        params.put("account", "15500000006");
        params.put("accountType", 1);
        params.put("appCode", "A000");
        params.put("digest", "6ea2604fa0204421b2579aac82d43214");
        params.put("imeiuuid", "359596063773059");
        params.put("sourceType", "android");
        params.put("ts", 945700);
        params.put("createTime", DateTools.parse("2016-1-20"));
        System.out.println(JsonTools.toLogString(params));
        System.out.println(JsonTools.toJsonString(params));
    }
}
