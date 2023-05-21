package com.gitee.qdbp.able.matches;

import java.util.List;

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

    public List<? extends StringExtractor> getExtractors() {
        return extractors;
    }

    @Override
    public LocatedSubString extractFirst(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            StringExtractor extractor = extractors.get(i);
            LocatedSubString result = extractor.extractFirst(string);
            if (result != null) {
                if (!result.containsExtra("index")) {
                    result.putExtra("index", i);
                }
                if (!result.containsExtra("rule")) {
                    result.putExtra("rule", extractor);
                }
                return result;
            }
        }
        return null;
    }

    @Override
    public LocatedSubStrings extractAll(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            StringExtractor extractor = extractors.get(i);
            LocatedSubStrings result = extractor.extractAll(string);
            if (result != null) {
                if (!result.containsExtra("index")) {
                    result.putExtra("index", i);
                }
                if (!result.containsExtra("rule")) {
                    result.putExtra("rule", extractor);
                }
                return result;
            }
        }
        return null;
    }
}
