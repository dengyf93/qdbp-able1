package com.gitee.qdbp.able.instance;

import java.io.File;
import java.io.FileFilter;
import java.io.Serializable;
import com.gitee.qdbp.able.matches.FileMatcher;
import com.gitee.qdbp.able.matches.WrapFileMatcher;

/**
 * 根据StringMatcher筛选文件的过滤器
 *
 * @author zhaohuihua
 * @version 20200229
 */
public class WithMatcherFileFilter implements FileFilter, Serializable {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;
    /** 匹配规则 **/
    private FileMatcher matcher;

    /** 默认构造函数 **/
    public WithMatcherFileFilter() {
    }

    /**
     * 构造函数<br>
     * regexp:开头的解析为RegexpStringMatcher<br>
     * ant:开头的解析为AntStringMatcher<br>
     * equals:开头的解析为EqualsStringMatcher<br>
     * contains:开头的解析为ContainsStringMatcher<br>
     * 其余的也解析为ContainsStringMatcher<br>
     *
     * @param matcher 文件名匹配规则
     */
    public WithMatcherFileFilter(String matcher) {
        this(WrapFileMatcher.parseMatcher(matcher, false));
    }

    /**
     * 构造函数
     *
     * @param matcher 文件名匹配规则
     */
    public WithMatcherFileFilter(FileMatcher matcher) {
        this.matcher = matcher;
    }

    @Override
    public boolean accept(File file) {
        if (matcher == null) {
            // 未设置文件匹配规则就等于遍历所有文件, 因此返回true
            return true;
        }
        return matcher.matches(file);
    }

    /** 文件匹配规则 **/
    public FileMatcher getMatcher() {
        return matcher;
    }

    /** 文件匹配规则 **/
    public void setMatcher(FileMatcher matcher) {
        this.matcher = matcher;
    }

    @Override
    public String toString() {
        return matcher == null ? "matcher=null" : matcher.toString();
    }

}
