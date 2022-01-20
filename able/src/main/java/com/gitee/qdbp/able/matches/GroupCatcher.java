package com.gitee.qdbp.able.matches;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.SubString;

/**
 * 字符串组捕获接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface GroupCatcher {

    Map<Integer, SubString> catchFirst(String string);

    List<Map<Integer, SubString>> catchAll(String string);
}
