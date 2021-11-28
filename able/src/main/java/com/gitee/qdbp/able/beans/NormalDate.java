package com.gitee.qdbp.able.beans;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * NormalDate, 此实现类改写了toString()方法<br>
 * 输出标准格式的时间 ( yyyy-MM-dd HH:mm:ss.SSS )
 *
 * @author zhaohuihua
 * @version 20211114
 */
public class NormalDate extends Date {

    private static final long serialVersionUID = 1L;
    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    public NormalDate() {
        super();
    }

    public NormalDate(Date date) {
        super(date.getTime());
    }

    public NormalDate(long time) {
        super(time);
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat(PATTERN);
        return sdf.format(this);
    }
}
