package com.gitee.qdbp.tools.parse;

import java.util.List;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 字符串解析
 *
 * @author zhaohuihua
 * @version 20210424
 */
public class StringParser {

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

    /**
     * 解析方法参数, 支持的参数形式如下:<br>
     * user.name, 'xxx', 'xxx,yyy',<br>
     * user.name + ', hello!', 'Hello ' + user.name + ', welcome!',<br>
     * 'Let\'s go', "Let's go", '8,000.00', '8,000.00(元)',<br>
     * Math.round(user.height), Math.round( Math.abs(user.height) ),<br>
     * StringTools.removeChars('8,000.00(元)', ',')
     * 
     * @param string 字符串
     * @param index 开始位置
     * @return 解析结果
     */
    public static MethodParamItems parseMethodParams(String string, int index) {
        return MethodParamParser.parse(string, index);
    }

    /** 跳过空白字符 **/
    public static int skipWhitespaceChars(String string, int index) {
        for (int i = index; i < string.length(); i++) {
            char c = string.charAt(i);
            if (StringTools.isAsciiWhitespace(c)) {
                index++;
            } else {
                break;
            }
        }
        return index;
    }
}
