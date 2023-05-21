package com.gitee.qdbp.able.matches;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 字符串提取测试类
 *
 * @author zhaohuihua
 * @version 20220112
 */
@Test
public class StringExtractorTest {

    @Test
    public void testStringExtractor() {
        RegexpStringExtractor extractor = new RegexpStringExtractor("[+-]?(\\d+)", 1);
        String string = "aabbcc+1122ddee-33ff44";
        LocatedSubString first = extractor.extractFirst(string);
        System.out.println(first);
        Assert.assertEquals(first.getGroupContent(), "1122");
        Assert.assertEquals(first.getGroupStartIndex(), 7);
        Assert.assertEquals(first.getGroupEndIndex(), 11);
        Assert.assertEquals(first.getMatchContent(), "+1122");
        Assert.assertEquals(first.getMatchStartIndex(), 6);
        Assert.assertEquals(first.getMatchEndIndex(), 11);
        System.out.println("------------");
        LocatedSubStrings list = extractor.extractAll(string);
        System.out.println(ConvertTools.joinToString(list, '\n'));
        Assert.assertEquals(list.size(), 3);
        LocatedSubString second = list.get(1);
        Assert.assertEquals(second.getGroupContent(), "33");
        Assert.assertEquals(second.getGroupStartIndex(), 16);
        Assert.assertEquals(second.getGroupEndIndex(), 18);
        Assert.assertEquals(second.getMatchContent(), "-33");
        Assert.assertEquals(second.getMatchStartIndex(), 15);
        Assert.assertEquals(second.getMatchEndIndex(), 18);
    }

    @Test
    public void testGroupExtractor() {
        RegexpGroupExtractor extractor = new RegexpGroupExtractor("([+-])?(\\d+)", 1, 2);
        String string = "aabbcc+1122ddee-33ff44";
        GroupSubString first = extractor.extractFirst(string);
        System.out.println(first);
        Assert.assertEquals(first.get(1).getContent(), "+");
        Assert.assertEquals(first.get(1).getStartIndex(), 6);
        Assert.assertEquals(first.get(1).getEndIndex(), 7);
        Assert.assertEquals(first.get(2).getContent(), "1122");
        Assert.assertEquals(first.get(2).getStartIndex(), 7);
        Assert.assertEquals(first.get(2).getEndIndex(), 11);
        Assert.assertEquals(first.getMatchContent(), "+1122");
        Assert.assertEquals(first.getMatchStartIndex(), 6);
        Assert.assertEquals(first.getMatchEndIndex(), 11);
        System.out.println("------------");
        GroupSubStrings list = extractor.extractAll(string);
        System.out.println(ConvertTools.joinToString(list, '\n'));
        Assert.assertEquals(list.size(), 3);
        GroupSubString second = list.get(1);
        Assert.assertEquals(second.get(1).getContent(), "-");
        Assert.assertEquals(second.get(1).getStartIndex(), 15);
        Assert.assertEquals(second.get(1).getEndIndex(), 16);
        Assert.assertEquals(second.get(2).getContent(), "33");
        Assert.assertEquals(second.get(2).getStartIndex(), 16);
        Assert.assertEquals(second.get(2).getEndIndex(), 18);
        Assert.assertEquals(second.getMatchContent(), "-33");
        Assert.assertEquals(second.getMatchStartIndex(), 15);
        Assert.assertEquals(second.getMatchEndIndex(), 18);
    }
}
