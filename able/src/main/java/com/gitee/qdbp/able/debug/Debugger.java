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

    /**
     * 记录日志
     *
     * @param formatted 已格式化的消息内容
     */
    void debug(Formatted formatted);

    class Formatted {

        private final String message;

        public Formatted(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    interface Aware {

        void setDebugger(Debugger debugger);
    }
}
