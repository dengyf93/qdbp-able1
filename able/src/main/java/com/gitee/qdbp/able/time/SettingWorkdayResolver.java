package com.gitee.qdbp.able.time;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.DateTools;

/**
 * 从外部设置中读取节假日的工作日接口
 *
 * @author zhaohuihua
 * @version 20210520
 */
public abstract class SettingWorkdayResolver extends BaseWorkdayResolver {

    // key=yyyyMM
    private final Map<Integer, ?> months = new HashMap<>();
    // key=yyyyMMdd
    private final Map<Integer, ?> holidays = new HashMap<>();
    // key=yyyyMMdd
    private final Map<Integer, ?> workdays = new HashMap<>();

    /** 按整月时间段从外部设置中读取节假日和工作日配置 **/
    protected Setting findSettings(Date minDate, Date maxDate) {
        return null;
    }

    @Override
    public boolean isWorkday(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return isWorkday(calendar);
    }

    @Override
    protected boolean isWorkday(Calendar date) {
        int day = getDateValue(date);
        if (!isCached(day)) {
            findSettings(date.getTime());
        }
        return isWorkday(day, date);
    }

    @Override
    public boolean isHoliday(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return isHoliday(calendar);
    }

    @Override
    protected boolean isHoliday(Calendar date) {
        int day = getDateValue(date);
        if (!isCached(day)) {
            findSettings(date.getTime());
        }
        return isHoliday(day, date);
    }

    protected boolean isWorkday(int day, Calendar date) {
        return workdays.containsKey(day) || !isWeekend(date) && !isHoliday(day, date);
    }

    protected boolean isHoliday(int day, Calendar date) {
        return holidays.containsKey(day);
    }

    protected void findSettings(Date date) {
        // 整月的读取节假日, 并前后各多取1个月的数据
        Date minDate = DateTools.toFirstTime(DateTools.addMonth(date, -1), Calendar.MONTH);
        Date maxDate = DateTools.toLastTime(DateTools.addMonth(date, 1), Calendar.MONTH);
        Setting setting = findSettings(minDate, maxDate);
        List<Date> holidays = setting == null ? null : setting.getHolidays();
        List<Date> workdays = setting == null ? null : setting.getWorkdays();
        putMonthToCache(minDate, maxDate);
        putDateToCache(holidays, workdays);
    }

    protected void putMonthToCache(Date minDate, Date maxDate) {
        // 生成月份缓存
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(minDate);
        while (calendar.getTime().getTime() <= maxDate.getTime()) {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH) + 1;
            this.months.put(year * 100 + month, null);
            calendar.add(Calendar.MONTH, calendar.get(Calendar.MONTH) + 1);
        }
    }

    protected void putDateToCache(List<Date> holidays, List<Date> workdays) {
        // 生成节假日缓存
        if (holidays != null && !holidays.isEmpty()) {
            for (Date date : holidays) {
                int day = getDateValue(date);
                this.holidays.put(day, null);
            }
        }
        // 生成工作日缓存
        if (workdays != null && !workdays.isEmpty()) {
            for (Date date : workdays) {
                int day = getDateValue(date);
                this.workdays.put(day, null);
            }
        }
    }

    protected boolean isCached(int day) {
        return months.containsKey(day / 100);
    }

    protected int getDateValue(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return getDateValue(calendar);
    }

    private int getDateValue(Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return year * 10000 + month * 100 + day;
    }

    public static class Setting implements Serializable {
        private static final long serialVersionUID = -4206801241818872929L;

        private List<Date> holidays;
        private List<Date> workdays;

        public Setting() {
        }

        public Setting(List<Date> holidays, List<Date> workdays) {
            this.holidays = holidays;
            this.workdays = workdays;
        }

        public List<Date> getHolidays() {
            return holidays;
        }

        public void setHolidays(List<Date> holidays) {
            this.holidays = holidays;
        }

        public List<Date> getWorkdays() {
            return workdays;
        }

        public void setWorkdays(List<Date> workdays) {
            this.workdays = workdays;
        }
    }
}
