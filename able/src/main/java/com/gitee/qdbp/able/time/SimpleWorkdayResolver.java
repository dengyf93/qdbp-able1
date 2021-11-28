package com.gitee.qdbp.able.time;

import java.util.Date;

/**
 * 简单的工作日接口 (只能识别周末, 不能识别节假日)
 *
 * @author zhaohuihua
 * @version 20210520
 */
public class SimpleWorkdayResolver extends BaseWorkdayResolver {

    @Override
    public boolean isHoliday(Date date) {
        return false;
    }
}