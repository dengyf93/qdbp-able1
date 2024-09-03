package com.gitee.qdbp.able.debug;

import java.math.BigDecimal;
import java.util.Date;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * Debugger测试类
 * 
 * @author zhaohuihua
 * @version 20240823
 */
public class DebuggerTest {

    private static final ConsoleDebugger log = new ConsoleDebugger("HH:mm:ss.SSS");

    public static void main(String[] args) {

        log.debug("test");

        log.debug("test, name={}, date={}, number={}", "zhh", new Date(), new BigDecimal("0.97650000"));

        log.debug("test, name={}, date={}, number={}", "zhh", 12345);

        Exception e = new ServiceException(ResultCode.ACCESS_DENIED);

        log.debug("test, name={}, date={}, number={}", "zhh", 12345, e);

        log.debug("test, name={}, date={}, number={}", "zhh", new Date(), 12345, e);
    }
}
