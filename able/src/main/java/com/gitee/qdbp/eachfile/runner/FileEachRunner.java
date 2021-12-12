package com.gitee.qdbp.eachfile.runner;

import java.io.File;
import java.io.FileFilter;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLDecoder;
import com.gitee.qdbp.able.debug.ConsoleDebugger;
import com.gitee.qdbp.able.debug.Debugger;
import com.gitee.qdbp.eachfile.process.FileProcessor;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.wait.SingleLock;

/**
 * 文件遍历工具
 *
 * @author zhaohuihua
 * @version 190719
 */
public class FileEachRunner extends Thread {

    private final String root;
    private final FileProcessor processor;
    private final FileFilter fileFilter;
    private final Debugger debugger;
    private SingleLock lock;

    public FileEachRunner(String root, FileProcessor processor) {
        this(root, null, processor, null);
    }

    public FileEachRunner(String root, FileProcessor processor, Debugger listener) {
        this(root, null, processor, listener);
    }

    public FileEachRunner(String root, FileFilter fileFilter, FileProcessor processor, Debugger debugger) {
        this.root = PathTools.concat(true, root, "/");
        this.fileFilter = fileFilter;
        this.processor = processor;
        this.debugger = debugger != null ? debugger : new ConsoleDebugger();
        if (this.processor instanceof Debugger.Aware) {
            ((Debugger.Aware) this.processor).setDebugger(this.debugger);
        }
    }

    @Override
    public void run() {
        try {
            processor.init(root);
        } catch (Exception e) {
            debugger.debug("Failed to call init()", e);
            return;
        }

        File folder = new File(root);
        if (!checkRoot(folder)) {
            return;
        }

        try {
            each(folder);
        } catch (Exception e) {
            debugger.debug("Failed to each folder", e);
        } finally {
            try {
                processor.destroy(root);
            } catch (Exception e) {
                debugger.debug("Failed to call destroy()", e);
            } finally {
                if (lock != null) {
                    lock.signal();
                }
            }
        }
    }

    public void await() {
        if (this.lock == null) {
            this.lock = new SingleLock();
            this.lock.await();
        }
    }

    protected void each(File folder) {
        File[] files;
        if (fileFilter == null) {
            files = folder.listFiles();
        } else {
            files = folder.listFiles(fileFilter);
        }
        if (files == null || files.length == 0) {
            return;
        }
        for (File file : files) {
            if (file.isFile()) {
                processor.fileProcess(root, file);
            } else if (file.isDirectory()) {
                boolean isContinue = processor.folderProcess(root, file);
                if (isContinue) {
                    each(file);
                }
            }
        }
    }

    protected boolean checkRoot(File root) {
        if (root.isFile()) {
            debugger.debug("根路径必须是文件夹");
            return false;
        } else {
            return true;
        }
    }

    public String getRoot() {
        return root;
    }

    public FileProcessor getProcessor() {
        return processor;
    }

    public FileFilter getFileFilter() {
        return fileFilter;
    }

    public Debugger getDebugger() {
        return debugger;
    }

    /**
     * 获取指定类所在的classpath
     * 
     * @param clazz 指定类
     * @return classpath
     */
    public static String getClasspath(Class<?> clazz) {
        // 获取与JAR包自身所在的文件夹
        // project-path/target/classes/
        URL url = clazz.getResource("/");
        if (url != null) {
            return PathTools.toUriPath(url);
        } else { // jar包中获取为空
            // project-path/target/classes/com/gitee/qdbp/.../
            // jar:file:/F:/project-path/xxx.jar!/com/gitee/qdbp/.../
            url = clazz.getResource("");
            assert url != null;
            String p = PathTools.toUriPath(url);
            p = StringTools.removePrefix(p, "jar://");
            p = StringTools.removePrefix(p, "jar:");
            p = StringTools.removePrefix(p, "file:");
            int index = p.indexOf('!');
            if (index > 0) {
                p = PathTools.removeFileName(p.substring(0, index));
            }
            if ((p.length() > 2) && (p.charAt(2) == ':')) {
                // "/c:/foo/" --> "c:/foo/"
                p = p.substring(1);
            }
            if (!new File(p).exists() && p.contains("%")) {
                try {
                    p = URLDecoder.decode(p, "UTF-8");
                    if (!new File(p).exists()) {
                        p = URLDecoder.decode(p, "GBK");
                    }
                } catch (UnsupportedEncodingException ignore) {
                }
            }
            return p;
        }
    }
}
