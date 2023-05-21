package com.gitee.qdbp.matches;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.matches.StringReplacer;
import com.gitee.qdbp.able.matches.WrapStringReplacer;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * StringMatcherParserTest
 *
 * @author zhaohuihua
 * @version 20220206
 */
@Test
public class StringReplacerParserTest {

    private static final Logger log = LoggerFactory.getLogger(StringReplacerParserTest.class);

    @Test
    public void test() {
        List<KeyString> sources = new ArrayList<>();
        sources.add(new KeyString("负债和所有者权益", "负债及所有者权益"));
        sources.add(new KeyString("分配股利、利润或偿付利息支付的现金", "分配股利、利润或偿付利息所支付的现金"));
        sources.add(new KeyString("年初现金及现金等价物余额", "期初现金及现金等价物余额"));
        sources.add(new KeyString("年末现金及现金等价物余额", "期末现金及现金等价物余额"));
        sources.add(new KeyString("盈余公积金", "盈余公积"));
        sources.add(new KeyString("资本公积", "资本公积"));
        StringReplacer replacer = WrapStringReplacer.parseReplacers(getReplaceRules());
        System.out.println(replacer.toString());
        System.out.println();
        for (KeyString source : sources) {
            String target = replacer.replace(source.getKey());
            System.out.println(source + "\t\t" + target);
            Assert.assertEquals(target, source.getValue());
        }
    }

    private static String getReplaceRules() {
        String filePath = "replace-rules.txt";
        URL url = PathTools.findClassResource(StringReplacerParserTest.class, filePath);
        try {
            return PathTools.downloadString(url);
        } catch (IOException e) {
            log.error("FailedToReadTitleClearSymbols", e);
            return null;
        }
    }
}
