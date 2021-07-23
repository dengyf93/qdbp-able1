package com.gitee.qdbp.able.i18n;

import java.util.Locale;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.excel.ExcelErrorCode;

@Test
public class LocaleTest {

    @Test(priority = 1)
    public void testDefaultLocale() throws Exception {
        Locale locale = LocaleTools.getCurrentLocale();
        Assert.assertEquals(locale.getLanguage(), "en");
    }

    @Test(priority = 2)
    public void testMessage1() throws Exception {
        try {
            throw new ServiceException(ResultCode.REMOTE_SERVICE_ERROR);
        } catch (ServiceException e) {
            Assert.assertEquals(e.getMessage(), "remote service error");
        }
    }

    @Test(priority = 3)
    public void testMessage2() throws Exception {
        try {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR);
        } catch (ServiceException e) {
            Assert.assertEquals(e.getMessage(), "server inner error");
        }
    }

    @Test(priority = 4)
    public void testMessage3() throws Exception {
        try {
            throw new ServiceException(ExcelErrorCode.EXCEL_DATA_FORMAT_ERROR);
        } catch (ServiceException e) {
            Assert.assertEquals(e.getMessage(), "excel data format error");
        }

        // 设置区域为英文
        LocaleTools.setCurrentLocale(Locale.forLanguageTag("zh-CN"));
        try {
            throw new ServiceException(ExcelErrorCode.EXCEL_DATA_FORMAT_ERROR);
        } catch (ServiceException e) {
            Assert.assertEquals(e.getMessage(), "数据格式错误");
        }
    }
}
