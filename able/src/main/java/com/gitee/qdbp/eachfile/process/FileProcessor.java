package com.gitee.qdbp.eachfile.process;

import java.io.File;

/**
 * 文件处理接口
 *
 * @author zhaohuihua
 * @version 20200218
 */
public interface FileProcessor {

    /** 初始化 **/
    void init(String root);

    /** 销毁 **/
    void destroy(String root);

    /**
     * 处理文件
     * 
     * @param root 根目录
     * @param file 待处理的文件
     */
    void fileProcess(String root, File file);

    /**
     * 处理文件夹
     * 
     * @param root 根目录
     * @param folder 待处理的文件夹
     * @return 是否继续, false表示跳过文件夹下面的文件
     */
    boolean folderProcess(String root, File folder);
}
