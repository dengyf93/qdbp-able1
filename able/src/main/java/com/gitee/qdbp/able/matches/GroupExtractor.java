package com.gitee.qdbp.able.matches;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.SubString;

/**
 * 字符串组提取接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface GroupExtractor {

    Map<Integer, SubString> extractFirst(String string);

    List<Map<Integer, SubString>> extractAll(String string);
}
