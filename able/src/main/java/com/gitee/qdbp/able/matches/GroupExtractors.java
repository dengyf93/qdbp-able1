package com.gitee.qdbp.able.matches;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.SubString;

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

    @Override
    public Map<Integer, SubString> extractFirst(String string) {
        for (GroupExtractor extractor : extractors) {
            Map<Integer, SubString> result = extractor.extractFirst(string);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    @Override
    public List<Map<Integer, SubString>> extractAll(String string) {
        for (GroupExtractor extractor : extractors) {
            List<Map<Integer, SubString>> result = extractor.extractAll(string);
            if (result != null) {
                return result;
            }
        }
        return null;
    }
}
