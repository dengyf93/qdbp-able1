package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.able.instance.PlaceholderFormatter;

public class PlaceholderFormatterTest {

    public static void main(String[] args) {
        PlaceholderFormatter formatter = PlaceholderFormatter.defaults();
        System.out.println(formatter.format("temp/{yyyyMMdd}/{HHmmss}{SSS}{random:10}.{ext}", null));

        Map<String, Object> map = new HashMap<>();
        map.put("ext", "png");
        System.out.println(formatter.format("temp/{yyyyMMdd}/{HHmmss}{SSS}{random:10}.{ext}", map));

        System.out.println(formatter.format("temp/{yyyyMMdd}/{uuid}.{ext}", map));
    }
}
