package com.gitee.qdbp.able.matches;

import java.util.List;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 字符串提取测试类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class StringExtractorTest {

    public static void main(String[] args) {
        RegexpStringExtractor extractor = new RegexpStringExtractor("(\\d+)", 1);
        String string = "aabbcc1122ddee33ff44";
        List<SubString> result = extractor.extractAll(string);
        System.out.println(ConvertTools.joinToString(result, '\n'));
    }
}
