package com.gitee.qdbp.able.matches;

import java.util.List;

/**
 * 字符串组提取集合实现类
 *
 * @author zhaohuihua
 * @version 20220112
 */
public class GroupExtractors implements GroupExtractor {
    private final List<? extends GroupExtractor> extractors;

    public <T extends GroupExtractor> GroupExtractors(List<T> extractors) {
        this.extractors = extractors;
    }

    public List<? extends GroupExtractor> getExtractors() {
        return extractors;
    }

    @Override
    public GroupSubString extractFirst(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            GroupExtractor extractor = extractors.get(i);
            GroupSubString result = extractor.extractFirst(string);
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
    public GroupSubStrings extractAll(String string) {
        for (int i = 0, z = extractors.size(); i < z; i++) {
            GroupExtractor extractor = extractors.get(i);
            GroupSubStrings result = extractor.extractAll(string);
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
