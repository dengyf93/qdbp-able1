package com.gitee.qdbp.tools.files;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import com.gitee.qdbp.able.exception.ResourceNotFoundException;
import com.gitee.qdbp.able.matches.StringMatcher;

/**
 * zip压缩工具
 *
 * @author zhaohuihua
 * @version 160223
 */
public class ZipTools {

    /**
     * ZIP文件解压
     *
     * @param srcPath 源文件
     * @param saveFolder 保存文件的路径
     * @return 解压后的文件相对路径
     */
    public static List<String> decompression(String srcPath, String saveFolder) throws IOException {
        return decompression(new File(srcPath), saveFolder, StandardCharsets.UTF_8);
    }

    /**
     * ZIP文件解压
     *
     * @param srcPath 源文件
     * @param saveFolder 保存文件的路径
     * @param charset 编码格式
     * @return 解压后的文件相对路径
     */
    public static List<String> decompression(String srcPath, String saveFolder, Charset charset) throws IOException {
        return decompression(new File(srcPath), saveFolder, StandardCharsets.UTF_8);
    }

    /**
     * ZIP文件解压
     * 
     * @param srcFile 源文件
     * @param saveFolder 保存文件的路径
     * @return 解压后的文件相对路径
     */
    public static List<String> decompression(File srcFile, String saveFolder) throws IOException {
        return decompression(srcFile, saveFolder, StandardCharsets.UTF_8);
    }

    /**
     * ZIP文件解压
     *
     * @param srcFile 源文件
     * @param saveFolder 保存文件的路径
     * @param charset 编码格式
     * @return 解压后的文件相对路径
     */
    public static List<String> decompression(File srcFile, String saveFolder, Charset charset) throws IOException {
        if (!srcFile.exists()) { // 判断源文件是否存在
            throw new ResourceNotFoundException(srcFile.getPath());
        }
        List<String> relativePaths = new ArrayList<>();
        String fileName = PathTools.removeExtension(srcFile.getName()) + '/';
        // 开始解压
        try (ZipFile zipFile = new ZipFile(srcFile, charset)) {
            Enumeration<?> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry) entries.nextElement();
                String relativePath = entry.getName();
                // 如果第一级路径与ZIP文件名相同, 则去掉这一级路径
                if (relativePath.startsWith(fileName)) {
                    relativePath = relativePath.substring(fileName.length());
                }
                if (entry.isDirectory()) {
                    // 如果是文件夹, 就创建文件夹
                    String folder = PathTools.concat(saveFolder, relativePath);
                    FileTools.mkdirsIfNotExists(new File(folder), false);
                    continue;
                }

                // 文件保存路径
                File file = new File(PathTools.concat(saveFolder, relativePath));
                FileTools.mkdirsIfNotExists(file, true);
                // 将压缩文件内容写入文件中
                try (InputStream is = zipFile.getInputStream(entry); FileOutputStream os = new FileOutputStream(file)) {
                    FileTools.copy(is, os);
                    relativePaths.add(relativePath);
                }
            }
        }
        return relativePaths;
    }

    /**
     * 收集可压缩的文件
     *
     * @param rootFolder 文件夹路径
     * @param filter 文件过滤表达式, 如*.docx
     * @return 压缩项列表
     */
    public static List<FileItem> collectFiles(String rootFolder, String filter) {
        List<File> files = FileTools.collect(rootFolder, filter);
        return toFileItems(rootFolder, files);
    }

    /**
     * 收集可压缩的文件
     *
     * @param rootFolder 文件夹路径
     * @param relativePaths 相对路径, 可以是文件或文件夹(文件夹将会遍历所有子文件)
     * @return 压缩项列表
     */
    public static List<FileItem> collectFiles(String rootFolder, List<String> relativePaths) {
        List<File> files = FileTools.collect(rootFolder, relativePaths);
        return toFileItems(rootFolder, files);
    }

    /**
     * 收集可压缩的文件
     *
     * @param rootFolder 文件夹路径
     * @param usePath 按文件路径还是文件名匹配
     * @param matcher 匹配规则
     * @return 压缩项列表
     */
    public static List<FileItem> collectFiles(String rootFolder, boolean usePath, StringMatcher matcher) {
        List<File> files = FileTools.treelist(rootFolder, usePath, matcher);
        return toFileItems(rootFolder, files);
    }

    /**
     * 将文件列表转换为压缩项列表
     * 
     * @param rootFolder 文件夹路径
     * @param files 文件列表
     * @return 压缩项列表
     */
    public static List<FileItem> toFileItems(String rootFolder, List<File> files) {
        String rootAbsoluteFolder = PathTools.getAbsoluteFolder(rootFolder);
        if (files == null) {
            return null;
        }
        List<FileItem> items = new ArrayList<>();
        for (File file : files) {
            String relativePath = PathTools.relativize(rootAbsoluteFolder, file.getAbsolutePath());
            items.add(new FileItem(relativePath, file));
        }
        return items;
    }

    /**
     * 通过URL下载文件并压缩保存到指定位置
     *
     * @param items 待压缩的文件信息
     * @param savePath 保存路径
     */
    public static <T extends ZipItem> void compression(List<T> items, String savePath) throws IOException {
        compression(items, savePath, StandardCharsets.UTF_8);
    }

    /**
     * 通过URL下载文件并压缩保存到指定位置
     *
     * @param items 待压缩的文件信息
     * @param savePath 保存路径
     * @param charset 编码格式
     */
    public static <T extends ZipItem> void compression(List<T> items, String savePath, Charset charset)
            throws IOException {
        FileTools.mkdirsIfNotExists(savePath);
        try (FileOutputStream fos = new FileOutputStream(savePath)) {
            compression(items, fos, charset);
        }
    }

    /**
     * 通过URL下载文件并压缩
     *
     * @param items 待压缩的文件信息
     * @return 压缩文件的二进制数据
     */
    public static <T extends ZipItem> byte[] compression(List<T> items) throws IOException {
        return compression(items, StandardCharsets.UTF_8);
    }

    /**
     * 通过URL下载文件并压缩
     *
     * @param items 待压缩的文件信息
     * @return 压缩文件的二进制数据
     * @param charset 编码格式
     */
    public static <T extends ZipItem> byte[] compression(List<T> items, Charset charset) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            compression(items, baos, charset);
            return baos.toByteArray();
        }
    }

    /**
     * 通过URL下载文件并压缩到OutputStream中
     *
     * @param items 待压缩的文件信息
     * @param original OutputStream
     * @param charset 编码格式
     */
    private static <T extends ZipItem> void compression(List<T> items, OutputStream original, Charset charset)
            throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(original, charset)) {
            for (ZipItem i : items) {
                ZipEntry entry = new ZipEntry(i.getPath());
                zos.putNextEntry(entry);
                try (BufferedInputStream input = new BufferedInputStream(i.getInputStream())) {
                    FileTools.copy(input, zos);
                }
            }
        }
    }

    /**
     * zip配置
     *
     * @author zhaohuihua
     * @version 160223
     */
    public static abstract class ZipItem {

        /** 保存路径 **/
        private String path;

        /** 保存路径 **/
        public String getPath() {
            return path;
        }

        /** 保存路径 **/
        public void setPath(String path) {
            this.path = path;
        }

        public abstract InputStream getInputStream() throws IOException;
    }

    /**
     * 将URL内容保存到Zip文件中
     *
     * @author zhaohuihua
     * @version 160223
     */
    public static class UrlItem extends ZipItem {

        /** 下载地址 **/
        private URL url;

        public UrlItem() {
        }

        public UrlItem(String path, URL url) {
            super.path = path;
            this.url = url;
        }

        public UrlItem(String path, String url) {
            super.path = path;
            try {
                this.url = new URL(url);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("url format error: " + url, e);
            }
        }

        /** 下载地址 **/
        public URL getUrl() {
            return url;
        }

        /** 下载地址 **/
        public void setUrl(URL url) {
            this.url = url;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return this.url.openStream();
        }
    }

    /**
     * 将文件内容保存到Zip文件中
     *
     * @author zhaohuihua
     * @version 160223
     */
    public static class FileItem extends ZipItem {

        /** 文件地址 **/
        private File file;

        public FileItem() {
        }

        public FileItem(String path, File file) {
            super.path = path;
            this.file = file;
        }

        public FileItem(String path, String file) {
            super.path = path;
            this.file = new File(file);
        }

        /** 文件地址 **/
        public File getFile() {
            return file;
        }

        /** 文件地址 **/
        public void setFile(File file) {
            this.file = file;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return Files.newInputStream(file.toPath());
        }
    }

    /**
     * 将String内容保存到Zip文件中
     *
     * @author zhaohuihua
     * @version 20210311
     */
    public static class StringItem extends ZipItem {

        /** String内容 **/
        private String content;
        /** 编码方式 **/
        private Charset charset;

        public StringItem() {
        }

        public StringItem(String path, String string) {
            super.path = path;
            this.content = string;
        }

        public StringItem(String path, String string, Charset charset) {
            super.path = path;
            this.content = string;
            this.charset = charset;
        }

        /** String内容 **/
        public String getContent() {
            return content;
        }

        /** String内容 **/
        public void setContent(String content) {
            this.content = content;
        }

        /** 编码方式 **/
        public Charset getCharset() {
            return charset;
        }

        /** 编码方式 **/
        public void setCharset(Charset charset) {
            this.charset = charset;
        }

        @Override
        public InputStream getInputStream() {
            Charset charset = this.charset != null ? this.charset : StandardCharsets.UTF_8;
            return new ByteArrayInputStream(content.getBytes(charset));
        }
    }

    /**
     * 将二进制数据保存到Zip文件中
     *
     * @author zhaohuihua
     * @version 20210311
     */
    public static class BytesItem extends ZipItem {

        /** 二进制数据 **/
        private byte[] content;

        public BytesItem() {
        }

        public BytesItem(String path, byte[] content) {
            super.path = path;
            this.content = content;
        }

        /** 二进制数据 **/
        public byte[] getContent() {
            return content;
        }

        /** 二进制数据 **/
        public void setContent(byte[] content) {
            this.content = content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }
    }
}
