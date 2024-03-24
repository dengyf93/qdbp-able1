package com.gitee.qdbp.able.debug;

import java.math.BigDecimal;
import java.text.DecimalFormat;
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

    private static final String DECIMAL_FORMAT = "#.##################";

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
            String fmt = StringTools.replace(format, "{}", "%s");
            Object[] params = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                Object item = args[i];
                if (item instanceof Date) {
                    params[i] = DateTools.toAutoString((Date) item);
                } else if (item instanceof Double) {
                    params[i] = new DecimalFormat(DECIMAL_FORMAT).format(item);
                } else if (item instanceof Number) {
                    params[i] = NumberTools.toPlainString((BigDecimal) item);
                } else {
                    params[i] = item;
                }
            }
            buffer.append(String.format(fmt, params));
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
