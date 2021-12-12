package com.gitee.qdbp.eachfile.process;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import com.gitee.qdbp.able.debug.Debugger;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 文件处理接口<br>
 * 包含与排除不能同时设置(如果同时设置以包含为准)
 *
 * @author zhaohuihua
 * @version 20200218
 */
public abstract class BaseFileProcessor implements FileProcessor, Debugger.Aware {

    /** 是否跳过文件夹 **/
    private final boolean skipFolder;
    /** 是否跳过文件 **/
    private final boolean skipFile;
    /** 包含的文件夹 **/
    private Map<String, Void> includeFolders;
    /** 排除的文件夹 **/
    private Map<String, Void> excludeFolders;
    /** 包含的文件名 **/
    private Map<String, Void> includeFileNames;
    /** 排除的文件名 **/
    private Map<String, Void> excludeFileNames;
    /** 包含的文件类型 **/
    private Map<String, Void> includeFileTypes;
    /** 排除的文件类型 **/
    private Map<String, Void> excludeFileTypes;
    /** 包含的文件名正则表达式 **/
    private Pattern includeFilePattern;
    /** 排除的文件名正则表达式 **/
    private Pattern excludeFilePattern;
    /** 日志接口 **/
    private Debugger debugger;

    public BaseFileProcessor(boolean skipFolder, boolean skipFile) {
        this.skipFolder = skipFolder;
        this.skipFile = skipFile;
    }

    @Override
    public void init(String root) {
    }

    @Override
    public void destroy(String root) {
    }

    protected void setIncludeFolders(String... includeFolders) {
        this.includeFolders = toKeyMaps(includeFolders);
    }

    protected void setExcludeFolders(String... excludeFolders) {
        this.excludeFolders = toKeyMaps(excludeFolders);
    }

    protected void setIncludeFileNames(String... includeFileNames) {
        this.includeFileNames = toKeyMaps(includeFileNames);
    }

    protected void setExcludeFileNames(String... excludeFileNames) {
        this.excludeFileNames = toKeyMaps(excludeFileNames);
    }

    protected void setIncludeFileTypes(String... includeFileTypes) {
        this.includeFileTypes = toKeyMaps(includeFileTypes);
    }

    protected void setExcludeFileTypes(String... excludeFileTypes) {
        this.excludeFileTypes = toKeyMaps(excludeFileTypes);
    }

    protected void setIncludeFilePattern(String includeFilePattern) {
        this.includeFilePattern = Pattern.compile(includeFilePattern, Pattern.CASE_INSENSITIVE);
    }

    protected void setIncludeFilePattern(Pattern includeFilePattern) {
        this.includeFilePattern = includeFilePattern;
    }

    protected void setExcludeFilePattern(String excludeFilePattern) {
        this.excludeFilePattern = Pattern.compile(excludeFilePattern, Pattern.CASE_INSENSITIVE);
    }

    protected void setExcludeFilePattern(Pattern excludeFilePattern) {
        this.excludeFilePattern = excludeFilePattern;
    }

    public static Map<String, Void> toKeyMaps(String... keys) {
        Map<String, Void> map = new HashMap<>();
        for (String item : keys) {
            String[] array = StringTools.split(item, ',');
            for (String key : array) {
                map.put(key == null ? null : key.toLowerCase(), null);
            }
        }
        return map;
    }

    /**
     * 检查文件
     * 
     * @param root 根目录
     * @param file 待处理的文件
     * @return 是否处理
     */
    protected boolean doFileCheck(String root, File file) {
        return true;
    }

    /**
     * 处理文件
     * 
     * @param root 根目录
     * @param file 待处理的文件
     */
    protected void doFileProcess(String root, File file) {
    }

    /**
     * 检查文件夹
     * 
     * @param root 根目录
     * @param folder 待处理的文件夹
     * @return 是否继续, true表示继续处理文件夹中的文件或子文件夹, false表示跳过文件夹
     */
    protected boolean doFolderCheck(String root, File folder) {
        return true;
    }

    /**
     * 处理文件夹
     * 
     * @param root 根目录
     * @param folder 待处理的文件夹
     * @return 是否继续, true表示继续处理文件夹中的文件或子文件夹, false表示跳过文件夹
     */
    protected boolean doFolderProcess(String root, File folder) {
        return true;
    }

    @Override
    public final void fileProcess(String root, File file) {
        String fileName = file.getName().toLowerCase();
        if (includeFileNames != null && !includeFileNames.containsKey(fileName)) {
            return;
        } else if (excludeFileNames != null && excludeFileNames.containsKey(fileName)) {
            return;
        }
        String extension = PathTools.getExtension(fileName, false);
        if (extension != null) {
            extension = extension.toLowerCase();
        }
        if (includeFileTypes != null && !includeFileTypes.containsKey(extension)) {
            return;
        } else if (excludeFileTypes != null && excludeFileTypes.containsKey(extension)) {
            return;
        }
        if (includeFilePattern != null && !includeFilePattern.matcher(fileName).find()) {
            return;
        } else if (excludeFilePattern != null && excludeFilePattern.matcher(fileName).find()) {
            return;
        }
        if (!doFileCheck(root, file)) {
            return;
        }
        if (skipFile) {
            return;
        }
        doFileProcess(root, file);
    }

    @Override
    public final boolean folderProcess(String root, File folder) {
        String fileName = folder.getName().toLowerCase();
        if (includeFolders != null && !includeFolders.containsKey(fileName)) {
            return false;
        } else if (excludeFolders != null && excludeFolders.containsKey(fileName)) {
            return false;
        }
        if (!doFolderCheck(root, folder)) {
            return false;
        }
        if (skipFolder) {
            return true;
        }
        return doFolderProcess(root, folder);
    }

    /** 日志接口 **/
    public Debugger getDebugger() {
        return debugger;
    }

    /** 日志接口 **/
    @Override
    public void setDebugger(Debugger listener) {
        this.debugger = listener;
    }

    protected void debug(String message, Object... args) {
        if (this.debugger != null) {
            this.debugger.debug(message, args);
        }
    }
}
