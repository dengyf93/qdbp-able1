package com.gitee.qdbp.able.time;

import java.util.Date;

/**
 * 工作日接口
 *
 * @author zhaohuihua
 * @version 20210520
 */
public interface WorkdayResolver {

    /** 是不是工作日 (既不是周末也不是节假日, 就是工作日) **/
    boolean isWorkday(Date date);

    /** 是不是周末 (周六和周日) **/
    boolean isWeekend(Date date);

    /** 是不是节假日 (可能与周末有重叠) **/
    boolean isHoliday(Date date);

    /** 获取本月第一个工作日 **/
    Date getFirstWorkdayOfMonth(Date date);

    /** 获取本月最后一个工作日 **/
    Date getLastWorkdayOfMonth(Date date);

    /** 加几个工作日 (返回的日期必定是工作日) **/
    Date addWorkday(Date date, int offset);

    /** 统计两个日期之间存在多少个工作日 **/
    int countWorkday(Date start, Date end);
}
