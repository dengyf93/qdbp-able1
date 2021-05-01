package com.gitee.qdbp.tools.parse;

import java.util.List;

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
        return SplitFields.split(fields);
    }
}
