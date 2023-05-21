package com.gitee.qdbp.eachfile.runner;

import java.io.File;
import java.io.FileFilter;
import com.gitee.qdbp.able.debug.ConsoleDebugger;
import com.gitee.qdbp.able.debug.Debugger;
import com.gitee.qdbp.eachfile.process.FileProcessor;
import com.gitee.qdbp.tools.files.PathTools;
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
    private boolean alive = true;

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
                debugger.debug("Success to each folder, the task has been finished!");
            } catch (Exception e) {
                debugger.debug("Failed to call destroy()", e);
            } finally {
                this.alive = false;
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

    /** 取消任务 **/
    public void cancel(long delay) {
        // 标记为结束
        this.alive = false;
        // 延时强杀
        new StopTask(this, delay, debugger).start();
    }

    /** 任务是否仍在运行中 **/
    public boolean isRunning() {
        return this.alive;
    }

    protected void each(File folder) {
        if (!alive) {
            debugger.debug("The task has been canceled!");
            return;
        }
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
            if (!alive) {
                debugger.debug("The task has been canceled!");
                return;
            }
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
            debugger.debug("The root path must be a folder");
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

    private static class StopTask extends Thread {
        private final Thread thread;
        private final long delay;
        private final Debugger debugger;

        private StopTask(Thread thread, long delay, Debugger debugger) {
            this.thread = thread;
            this.delay = delay;
            this.debugger = debugger;
        }

        @Override
        @SuppressWarnings("deprecation")
        public void run() {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException ignore) {
            }
            if (thread.isAlive()) {
                thread.stop();
                debugger.debug("The task {} has been killed!", thread.getName());
            }
        }
    }
}
