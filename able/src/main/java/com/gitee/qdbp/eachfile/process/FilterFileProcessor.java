package com.gitee.qdbp.eachfile.process;

import java.util.regex.Pattern;

/**
 * 可以设置限制条件的处理器
 *
 * @author zhaohuihua
 * @version 20200426
 */
public abstract class FilterFileProcessor extends BaseFileProcessor {

    public FilterFileProcessor(boolean skipFolder, boolean skipFile) {
        super(skipFolder, skipFile);
    }

    @Override
    public void setIncludeFolders(String... includeFolders) {
        super.setIncludeFolders(includeFolders);
    }

    @Override
    public void setExcludeFolders(String... excludeFolders) {
        super.setExcludeFolders(excludeFolders);
    }

    @Override
    public void setIncludeFileNames(String... includeFileNames) {
        super.setIncludeFileNames(includeFileNames);
    }

    @Override
    public void setExcludeFileNames(String... excludeFileNames) {
        super.setExcludeFileNames(excludeFileNames);
    }

    @Override
    public void setIncludeFileTypes(String... includeFileTypes) {
        super.setIncludeFileTypes(includeFileTypes);
    }

    @Override
    public void setExcludeFileTypes(String... excludeFileTypes) {
        super.setExcludeFileTypes(excludeFileTypes);
    }

    @Override
    public void setIncludeFilePattern(String includeFilePattern) {
        super.setIncludeFilePattern(includeFilePattern);
    }

    @Override
    public void setIncludeFilePattern(Pattern includeFilePattern) {
        super.setIncludeFilePattern(includeFilePattern);
    }

    @Override
    public void setExcludeFilePattern(String excludeFilePattern) {
        super.setExcludeFilePattern(excludeFilePattern);
    }

    @Override
    public void setExcludeFilePattern(Pattern excludeFilePattern) {
        super.setExcludeFilePattern(excludeFilePattern);
    }
}
