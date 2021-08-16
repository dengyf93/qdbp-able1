package com.gitee.qdbp.able.debug;

import com.gitee.qdbp.able.matches.StringMatcher;

/**
 * 调试信息收集类
 *
 * @author zhaohuihua
 * @version 20210528
 */
public class BufferedDebugger extends BaseDebugger {

    private final StringBuffer buffer = new StringBuffer();

    public BufferedDebugger() {
        super();
    }

    public BufferedDebugger(String timePattern) {
        super(timePattern);
    }

    public BufferedDebugger(StringMatcher errorMatcher) {
        super(errorMatcher);
    }

    public BufferedDebugger(String timePattern, StringMatcher errorMatcher) {
        super(timePattern, errorMatcher);
    }

    @Override
    public void debug(String format, Object... args) {
        makeMessage(buffer, format, args);
        buffer.append('\n');
    }

    @Override
    protected void log(String message) {
        throw new UnsupportedOperationException();
    }

    public String getBufferedMessages() {
        return buffer.toString();
    }
}
