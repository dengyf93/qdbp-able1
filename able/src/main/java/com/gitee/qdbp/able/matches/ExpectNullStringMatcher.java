package com.gitee.qdbp.able.matches;

import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 期望空字符串的匹配接口
 *
 * @author zhaohuihua
 * @version 20240622
 */
public class ExpectNullStringMatcher implements StringMatcher {

    /** 静态实例 **/
    public static final ExpectNullStringMatcher INSTANCE = new ExpectNullStringMatcher();

    @Override
    public boolean matches(String source) {
        return VerifyTools.isBlank(source);
    }
}
