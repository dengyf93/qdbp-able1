package com.gitee.qdbp.able.matches;

import java.util.List;
import com.gitee.qdbp.able.beans.SubString;

/**
 * 字符串捕获接口
 *
 * @author zhaohuihua
 * @version 20220112
 */
public interface StringCatcher {

    SubString catchFirst(String string);

    List<SubString> catchAll(String string);
}
