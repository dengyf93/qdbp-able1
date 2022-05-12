package com.gitee.qdbp.able.time;

import java.util.Calendar;
import java.util.Date;
import com.gitee.qdbp.tools.utils.DateTools;

/**
 * 工作日基础实现类
 *
 * @author zhaohuihua
 * @version 20210520
 */
public abstract class BaseWorkdayResolver implements WorkdayResolver {

    @Override
    public boolean isWorkday(Date date) {
        return !isWeekend(date) && !isHoliday(date);
    }

    protected boolean isWorkday(Calendar date) {
        return !isWeekend(date) && !isHoliday(date);
    }

    /** {@inheritDoc} **/
    @Override
    public boolean isWeekend(Date date) {
        int week = DateTools.getDayOfWeek(date);
        return week == Calendar.SATURDAY || week == Calendar.SUNDAY;
    }

    protected boolean isWeekend(Calendar date) {
        int week = date.get(Calendar.DAY_OF_WEEK);
        return week == Calendar.SATURDAY || week == Calendar.SUNDAY;
    }

    protected boolean isHoliday(Calendar date) {
        return isHoliday(date.getTime());
    }

    @Override
    public Date getFirstWorkdayOfMonth(Date date) {
        Calendar temp = Calendar.getInstance();
        temp.setTime(DateTools.toFirstTime(date, Calendar.MONTH));
        return eachFindWorkday(temp, 1);
    }

    @Override
    public Date getLastWorkdayOfMonth(Date date) {
        Calendar temp = Calendar.getInstance();
        temp.setTime(DateTools.toLastTime(date, Calendar.MONTH));
        return eachFindWorkday(temp, -1);
    }

    private Date eachFindWorkday(Calendar date, int offset) {
        int max = 100000;
        int index = 0;
        for (; index < max; index++) {
            if (isWorkday(date)) {
                return date.getTime();
            }
            date.add(Calendar.DAY_OF_MONTH, offset);
        }
        throw new IllegalStateException("Try " + index + " times and not found working day.");
    }

    @Override
    public Date addWorkday(Date date, int offset) {
        if (offset == 0) {
            throw new IllegalArgumentException("offset can't be equals zero.");
        }
        int number = offset > 0 ? 1 : -1;
        Calendar temp = Calendar.getInstance();
        temp.setTime(date);
        temp.add(Calendar.DAY_OF_MONTH, number);
        int max = 100000;
        int total = 0;
        int target = Math.abs(offset);
        for (int i = 0; i < max; i++) {
            if (isWorkday(temp)) {
                total++;
                if (total >= target) {
                    return temp.getTime();
                }
            }
            temp.add(Calendar.DAY_OF_MONTH, number);
        }
        throw new IllegalStateException("Try " + max + " times and not found working day.");
    }

    /** 统计两个日期之间存在多少个工作日 **/
    public int countWorkday(Date startDate, Date endDate) {
        Date start = DateTools.toStartTime(startDate);
        Date end = DateTools.toStartTime(endDate);
        if (start.getTime() == end.getTime()) {
            return 0;
        }
        Calendar curr = Calendar.getInstance();
        Calendar last = Calendar.getInstance();
        if (start.before(end)) {
            curr.setTime(start);
            last.setTime(end);
        } else {
            curr.setTime(end);
            last.setTime(start);
        }
        int total = 0;
        while (curr.before(last)) {
            curr.add(Calendar.DAY_OF_MONTH, 1);
            if (isWorkday(curr)) {
                total++;
            }
        }
        return total;
    }
}