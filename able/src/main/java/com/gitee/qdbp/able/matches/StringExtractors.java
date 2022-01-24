package com.gitee.qdbp.able.matches;

import java.util.List;
import com.gitee.qdbp.able.beans.SubString;

/**
 * 字符串提取集合实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class StringExtractors implements StringExtractor {
    private final List<? extends StringExtractor> extractors;

    public <T extends StringExtractor> StringExtractors(List<T> extractors) {
        this.extractors = extractors;
    }

    @Override
    public SubString extractFirst(String string) {
        for (StringExtractor extractor : extractors) {
            SubString result = extractor.extractFirst(string);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    @Override
    public List<SubString> extractAll(String string) {
        for (StringExtractor extractor : extractors) {
            List<SubString> result = extractor.extractAll(string);
            if (result != null) {
                return result;
            }
        }
        return null;
    }
}
