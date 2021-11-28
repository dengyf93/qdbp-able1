package com.gitee.qdbp.tools.time;

import java.net.URL;
import java.util.Date;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.time.FileWorkdayResolver;
import com.gitee.qdbp.able.time.SimpleWorkdayResolver;
import com.gitee.qdbp.able.time.WorkdayResolver;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.DateTools;

/**
 * WorkdayResolverTest
 *
 * @author zhaohuihua
 * @version 20211127
 */
@Test
public class WorkdayResolverTest {

    @Test
    public void testSimpleWorkdayResolver() {
        WorkdayResolver resolver = new SimpleWorkdayResolver();
        Assert.assertTrue(resolver.isWorkday(DateTools.parse("2021-11-25")));
        Assert.assertTrue(resolver.isWeekend(DateTools.parse("2021-11-27")));
    }

    @Test
    public void testFileWorkdayResolver() {
        URL url = PathTools.findClassResource(WorkdayResolverTest.class, "holidays.txt");
        WorkdayResolver resolver = new FileWorkdayResolver(url);
        Assert.assertTrue(resolver.isWeekend(DateTools.parse("2021-02-07")));
        Assert.assertTrue(resolver.isWorkday(DateTools.parse("2021-02-07")));
        Assert.assertFalse(resolver.isHoliday(DateTools.parse("2021-02-07")));

        Assert.assertTrue(resolver.isWeekend(DateTools.parse("2021-02-14")));
        Assert.assertFalse(resolver.isWorkday(DateTools.parse("2021-02-14")));
        Assert.assertTrue(resolver.isHoliday(DateTools.parse("2021-02-14")));

        Assert.assertFalse(resolver.isWeekend(DateTools.parse("2021-02-15")));
        Assert.assertFalse(resolver.isWorkday(DateTools.parse("2021-02-15")));
        Assert.assertTrue(resolver.isHoliday(DateTools.parse("2021-02-15")));

        testFirstWorkdayOfMonth(resolver, "2021-01-20", "2021-01-04");
        testLastWorkdayOfMonth(resolver, "2021-01-20", "2021-01-29");
        testFirstWorkdayOfMonth(resolver, "2021-02-20", "2021-02-01");
        testLastWorkdayOfMonth(resolver, "2021-02-20", "2021-02-26");
        testFirstWorkdayOfMonth(resolver, "2021-03-20", "2021-03-01");
        testLastWorkdayOfMonth(resolver, "2021-03-20", "2021-03-31");
        testFirstWorkdayOfMonth(resolver, "2021-04-20", "2021-04-01");
        testLastWorkdayOfMonth(resolver, "2021-04-20", "2021-04-30");
        testFirstWorkdayOfMonth(resolver, "2021-05-20", "2021-05-06");
        testLastWorkdayOfMonth(resolver, "2021-05-20", "2021-05-31");
        testFirstWorkdayOfMonth(resolver, "2021-10-20", "2021-10-08");
        testLastWorkdayOfMonth(resolver, "2021-10-20", "2021-10-29");
    }

    @Test
    public void testAddWorkday() {
        URL url = PathTools.findClassResource(WorkdayResolverTest.class, "holidays.txt");
        WorkdayResolver resolver = new FileWorkdayResolver(url);

        testAddWorkday(resolver, "2022-01-01", 1, "2022-01-04");
        testAddWorkday(resolver, "2021-12-31", 1, "2022-01-04");
        testAddWorkday(resolver, "2021-12-31", 2, "2022-01-05");
        testAddWorkday(resolver, "2021-12-31", 3, "2022-01-06");
        testAddWorkday(resolver, "2021-12-31", 4, "2022-01-07");
        testAddWorkday(resolver, "2021-12-31", 5, "2022-01-10");
        testAddWorkday(resolver, "2021-12-31", 6, "2022-01-11");
    }

    private void testFirstWorkdayOfMonth(WorkdayResolver resolver, String date, String target) {
        Date workday = resolver.getFirstWorkdayOfMonth(DateTools.parse(date));
        Assert.assertEquals(target, DateTools.toDateString(workday));
    }

    private void testLastWorkdayOfMonth(WorkdayResolver resolver, String date, String target) {
        Date workday = resolver.getLastWorkdayOfMonth(DateTools.parse(date));
        Assert.assertEquals(target, DateTools.toDateString(workday));
    }

    private void testAddWorkday(WorkdayResolver resolver, String date, int offset, String target) {
        Date workday = resolver.addWorkday(DateTools.parse(date), offset);
        Assert.assertEquals(target, DateTools.toDateString(workday));
    }
}
