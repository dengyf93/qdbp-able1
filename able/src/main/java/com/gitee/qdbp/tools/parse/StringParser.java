package com.gitee.qdbp.tools.parse;

import java.util.Iterator;
import java.util.List;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字符串解析
 *
 * @author zhaohuihua
 * @version 20210424
 */
public class StringParser {

    /**
     * 解析方法参数, 支持的参数形式如下:<br>
     * ( user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb'] )<br>
     * ( user.name + ', hello!', 'Hello ' + user.name + ', welcome!' )<br>
     * ( 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)' )<br>
     * ( Math.round(user.height), Math.round( Math.abs(user.height) ) )<br>
     * ( StringTools.removeChars('8,000.00(元)', ',') )<br>
     * ( {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } )
     *
     * @param string 字符串
     * @return 解析结果
     */
    public static MethodParamItems parseMethodParams(String string) {
        return MethodParamParser.parse(string, 0);
    }

    /**
     * 解析方法参数, 支持的参数形式如下:<br>
     * ( user.name, 'xxx', 'xxx,yyy', ['aaa', 'bbb'] )<br>
     * ( user.name + ', hello!', 'Hello ' + user.name + ', welcome!' )<br>
     * ( 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)' )<br>
     * ( Math.round(user.height), Math.round( Math.abs(user.height) ) )<br>
     * ( StringTools.removeChars('8,000.00(元)', ',') )<br>
     * ( {'a':'1','b':'2'} , { a:1, b:'xxx,yyy', c:[ {c1:'3'}, {c2:['aaa', 'bbb']} ] } )
     * 
     * @param string 字符串
     * @param index 开始位置
     * @return 解析结果
     */
    public static MethodParamItems parseMethodParams(String string, int index) {
        return MethodParamParser.parse(string, index);
    }

    /**
     * 拆分字段名<br>
     * "[0][1][2]text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "[0][1][2].text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "data[1].domain.text" 拆分为 [ "data", "1", "domain", "text" ]<br>
     * "data.'xx.yy'.domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data[xx.yy].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data['xx.yy'].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * 
     * @param fields 字段名字符串
     * @return 字段名数组
     */
    public static String[] splitFields(String fields) {
        List<String> result = splitsFields(fields);
        return result == null ? null : result.toArray(new String[0]);
    }

    /**
     * 拆分字段名<br>
     * "[0][1][2]text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "[0][1][2].text" 拆分为 [ "0", "1", "2", "text" ]<br>
     * "data[1].domain.text" 拆分为 [ "data", "1", "domain", "text" ]<br>
     * "data.'xx.yy'.domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data[xx.yy].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * "data['xx.yy'].domain.text" 拆分为 [ "data", "xx.yy", "domain", "text" ]<br>
     * 
     * @param fields 字段名字符串
     * @return 字段名数组
     */
    public static List<String> splitsFields(String fields) {
        List<String> fieldNames = SplitFields.split(fields);
        // 清除空值和this
        clearFieldNames(fieldNames);
        return fieldNames;
    }

    @SuppressWarnings("all")
    private static void clearFieldNames(List<String> fieldNames) {
        // 清除空值和this
        Iterator<String> iterator = fieldNames.iterator();
        while (iterator.hasNext()) {
            String next = iterator.next();
            if (VerifyTools.isBlank(next) || next.equals("this")) {
                iterator.remove();
            }
        }
    }

    /**
     * 判断是不是双引号包围的字符串
     * 
     * @param string 字符串
     * @return 是不是双引号包围的字符串
     */
    public static boolean isWrappedByDoubleQuotationMark(String string) {
        return ParseUtils.isWrappedByCharMark(string, '"');

    }

    /**
     * 判断是不是单引号包围的字符串
     * 
     * @param string 字符串
     * @return 是不是单引号包围的字符串
     */
    public static boolean isWrappedBySingleQuotationMark(String string) {
        return ParseUtils.isWrappedByCharMark(string, '\'');
    }

    /**
     * 清除左右的双引号, 文本中的斜杠双引号变成双引号<br>
     * 如 "It's \"me\"!" 转换为 It's "me"!
     * 
     * @param string 原字符串
     * @return 清除后的字符串
     */
    public static String unwrapDoubleQuotationMark(String string) {
        return ParseUtils.unwrapQuotationMark(string, '"');
    }

    /**
     * 清除左右的单引号, 文本中的斜杠单引号变成单引号<br>
     * 如 'Let\'s go!' 转换为 Let's go!
     * 
     * @param string 原字符串
     * @return 清除后的字符串
     */
    public static String unwrapSingleQuotationMark(String string) {
        return ParseUtils.unwrapQuotationMark(string, '\'');
    }

    /**
     * 清除左右的单引号或引号, 文本中的斜杠引号变成引号<br>
     * 如 'Let\'s go!' 转换为 Let's go!
     * 
     * @param string 原字符串
     * @return 清除后的字符串
     */
    public static String unwrapQuotationMark(String string) {
        if (isWrappedBySingleQuotationMark(string)) {
            return unwrapSingleQuotationMark(string);
        } else if (isWrappedByDoubleQuotationMark(string)) {
            return unwrapDoubleQuotationMark(string);
        } else {
            return string;
        }
    }
}
