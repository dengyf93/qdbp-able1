package com.gitee.qdbp.able.matches;

/**
 * 字符串替换接口
 *
 * @author zhaohuihua
 * @version 20200217
 */
public interface StringReplacer {

    /**
     * 替换字符串
     *
     * @param string 待替换的源字符串
     * @return 替换后的字符串
     */
    String replace(String string);

    /** 规则解析处理接口 **/
    interface Parser {
    }

    /** 基础的规则解析处理接口 **/
    interface ParserByBase extends Parser {

        /** 是否支持解析 **/
        boolean supports(String rule);

        /** 解析匹配规则 **/
        StringReplacer parse(String rule, String defaultMode);
    }

    /** 按mode解析的规则解析处理接口 **/
    interface ParserByMode extends Parser {

        /** 支持的匹配模式 **/
        String[] supportModes();

        /** 解析匹配规则 **/
        StringReplacer parse(String rule, String mode, String defaultMode);
    }
}
