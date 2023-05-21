package com.gitee.qdbp.able.matches;

/**
 * 字符串提取接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface StringExtractor {

    /**
     * 提取第1个匹配项
     *
     * @param string 原文本
     * @return 截取到的文本以及在原文中的位置
     */
    LocatedSubString extractFirst(String string);

    /**
     * 提取所有匹配项
     *
     * @param string 原文本
     * @return 截取到的文本以及在原文中的位置, 通过get(1)方式取指定组的匹配值
     */
    LocatedSubStrings extractAll(String string);
}
