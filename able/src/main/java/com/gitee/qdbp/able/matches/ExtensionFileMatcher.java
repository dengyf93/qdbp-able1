package com.gitee.qdbp.able.matches;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.matches.StringMatcher.Matches;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 文件后缀匹配规则<br>
 * new ExtensionFileMatcher("doc,docx,xls,xlsx");<br>
 *
 * @author zhaohuihua
 * @version 20230324
 */
public class ExtensionFileMatcher implements FileMatcher {

    /** 是否反转判断结果 **/
    private final boolean reverse;
    private final String pattern;
    private final Map<String, ?> extensions = new HashMap<>();

    public ExtensionFileMatcher(String extensions) {
        this(extensions, Matches.Positive);
    }

    public ExtensionFileMatcher(String extensions, Matches mode) {
        this.reverse = mode == Matches.Negative;
        this.pattern = extensions;
        List<String> items = StringTools.splits(extensions, ',');
        for (String extension : items) {
            this.extensions.put(extension.toLowerCase(), null);
        }
    }

    public ExtensionFileMatcher(List<String> extensions) {
        this(extensions, Matches.Positive);
    }

    public ExtensionFileMatcher(List<String> extensions, Matches mode) {
        this.reverse = mode == Matches.Negative;
        this.pattern = ConvertTools.joinToString(extensions);
        for (String extension : extensions) {
            this.extensions.put(extension.toLowerCase(), null);
        }
    }

    @Override
    public boolean matches(File source) {
        String extension = PathTools.getExtension(source.getName(), false).toLowerCase();
        return this.extensions.containsKey(extension) != reverse;
    }

    @Override
    public String toString() {
        if (reverse) {
            return "extension!:" + pattern;
        } else {
            return "extension:" + pattern;
        }
    }
}
