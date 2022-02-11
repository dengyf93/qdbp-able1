package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.beans.SubStrings;

/**
 * 字符串提取接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface StringExtractor {

    SubString extractFirst(String string);

    SubStrings extractAll(String string);
}
