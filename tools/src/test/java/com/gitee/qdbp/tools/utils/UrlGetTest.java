package com.gitee.qdbp.tools.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class UrlGetTest {

    public static void main(String[] args) throws IOException {
        System.out.println(getUrlContent("https://www.bing.com"));
    }

    public static String getUrlContent(String url) throws IOException {
        try (InputStream input = new URL(url).openStream();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            int length;
            byte[] buffer = new byte[1024];
            while ((length = input.read(buffer, 0, buffer.length)) > 0) {
                output.write(buffer, 0, length);
            }
            byte[] bytes = output.toByteArray();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }
}
