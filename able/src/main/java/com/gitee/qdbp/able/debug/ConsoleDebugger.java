package com.gitee.qdbp.able.debug;

import com.gitee.qdbp.able.matches.StringMatcher;

/**
 * 控制台调试信息输出实现类
 *
 * @author zhaohuihua
 * @version 20210528
 */
public class ConsoleDebugger extends BaseDebugger {

    public ConsoleDebugger() {
    }

    public ConsoleDebugger(String timePattern) {
        super(timePattern);
    }

    public ConsoleDebugger(StringMatcher errorMatcher) {
        super(errorMatcher);
    }

    public ConsoleDebugger(String timePattern, StringMatcher errorMatcher) {
        super(timePattern, errorMatcher);
    }

    @Override
    protected void log(String message) {
        System.out.println(message);
    }
}
