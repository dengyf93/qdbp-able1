package com.gitee.qdbp.able.debug;

import java.util.Date;
import java.util.List;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.NumberTools;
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

    @Override
    public void debug(Formatted formatted) {
        log(formatted.getMessage());
    }

    protected void makeMessage(StringBuffer buffer, String format, Object... args) {
        makeMessage(buffer, new Date(), format, args);
    }

    protected void makeMessage(StringBuffer buffer, Date time, String format, Object... args) {
        if (timePattern != null) {
            buffer.append(DateTools.format(time, timePattern)).append(' ');
        }
        if (args == null || args.length == 0) {
            buffer.append(format);
        } else {
            // 解决参数个数少于占位符时报错MissingFormatArgumentException的问题
            int count = StringTools.countSubstring(format, "{}");
            // 如果参数比占位符多, 且最后一个参数是异常类, 则输出异常堆栈
            Object last = args[args.length - 1];
            boolean traces = false;
            if (last instanceof Throwable) {
                if (count < args.length) {
                    traces = true;
                }
            }
            String fmt = StringTools.replace(format, "{}", "%s");
            Object[] params = new Object[count];
            for (int i = 0; i < count; i++) {
                if (i < args.length) {
                    params[i] = convertArgument(args[i]);
                } else {
                    params[i] = "{}";
                }
            }
            buffer.append(String.format(fmt, params));
            // 如果参数比占位符多, 且最后一个参数是异常类, 则输出异常堆栈
            if (traces) {
                List<String> errors = ThrowableToStrings.convert((Throwable) last, errorMatcher);
                buffer.append('\n').append(ConvertTools.joinToString(errors, '\n'));
            }
        }
    }

    /** 转换参数值 **/
    protected Object convertArgument(Object item) {
        if (item instanceof Date) {
            return DateTools.toAutoString((Date) item);
        } else if (item instanceof Number) {
            return NumberTools.toPlainString((Number) item);
        } else {
            return item;
        }
    }
}
