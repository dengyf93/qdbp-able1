package com.gitee.qdbp.able.model.file;

/**
 * 路径信息
 *
 * @author zhaohuihua
 * @version 20230312
 * @since 5.5.10
 */
public interface PathInfo {

    /** 文件所在目录 **/
    String getDirectory();

    /** 文件在目录下的相对路径 **/
    String getRelativePath();

    /** 完整路径 **/
    String getPath();

    /** 上级路径 **/
    String getParent();

    /** 文件名 **/
    String getName();

    /** 是不是文件 **/
    boolean isFile();

    /** 是不是目录 **/
    boolean isDirectory();

    /** 最后修改时间 **/
    long lastModified();

    /** 是否存在 **/
    boolean exists();

    /** 文件大小 **/
    long length();
}
