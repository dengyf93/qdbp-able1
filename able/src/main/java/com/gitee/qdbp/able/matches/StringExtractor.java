package com.gitee.qdbp.able.matches;

import java.util.List;
import com.gitee.qdbp.able.beans.SubString;

/**
 * 字符串提取接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface StringExtractor {

    SubString extractFirst(String string);

    List<SubString> extractAll(String string);
}
