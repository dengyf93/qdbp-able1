package com.gitee.qdbp.able.matches;

import java.util.List;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.beans.SubStrings;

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
    public SubString extractFirst(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            StringExtractor extractor = extractors.get(i);
            SubString result = extractor.extractFirst(string);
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
    public SubStrings extractAll(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            StringExtractor extractor = extractors.get(i);
            SubStrings result = extractor.extractAll(string);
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
