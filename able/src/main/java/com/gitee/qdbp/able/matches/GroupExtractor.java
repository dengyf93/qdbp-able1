package com.gitee.qdbp.able.matches;

/**
 * 字符串组提取接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface GroupExtractor {

    GroupSubString extractFirst(String string);

    GroupSubStrings extractAll(String string);
}
