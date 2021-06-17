package com.gitee.qdbp.able.debug;

/**
 * 用于临时收集调试信息
 *
 * @author zhaohuihua
 * @version 20210526
 */
public interface Debugger {

    /**
     * 记录日志
     * 
     * @param message 消息内容
     * @param args 占位符参数
     */
    void debug(String message, Object... args);

    public static interface Aware {

        void setDebugger(Debugger debugger);
    }
}
