package com.gitee.qdbp.able.debug;

import java.util.Date;
import java.util.List;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.ThrowableToStrings;

/**
 * 基础调试信息输出实现类
 *
 * @author zhaohuihua
 * @version 20210528
 */
public abstract class BaseDebugger implements Debugger {

    protected String timePattern;
    protected StringMatcher errorMatcher;

    public BaseDebugger() {
    }

    public BaseDebugger(String timePattern) {
        this.timePattern = timePattern;
    }

    public BaseDebugger(StringMatcher errorMatcher) {
        this.errorMatcher = errorMatcher;
    }

    public BaseDebugger(String timePattern, StringMatcher errorMatcher) {
        this.timePattern = timePattern;
        this.errorMatcher = errorMatcher;
    }

    protected abstract void log(String message);

    @Override
    public void debug(String format, Object... args) {
        StringBuffer buffer = new StringBuffer();
        makeMessage(buffer, format, args);
        log(buffer.toString());
    }

    protected void makeMessage(StringBuffer buffer, String format, Object... args) {
        if (timePattern != null) {
            buffer.append(DateTools.format(new Date(), timePattern)).append(' ');
        }
        if (args == null || args.length == 0) {
            buffer.append(format);
        } else {
            String fmt = StringTools.replace(format, "{}", "%s");
            buffer.append(String.format(fmt, args));
            // 如果参数比占位符多, 且最后一个参数是异常类, 则输出异常堆栈
            Object last = args[args.length - 1];
            if (last instanceof Throwable) {
                int placeholders = StringTools.countSubstring(fmt, "%s");
                if (placeholders < args.length) {
                    List<String> errors = ThrowableToStrings.convert((Throwable) last, errorMatcher);
                    buffer.append('\n').append(ConvertTools.joinToString(errors, '\n'));
                }
            }
        }
    }
}
