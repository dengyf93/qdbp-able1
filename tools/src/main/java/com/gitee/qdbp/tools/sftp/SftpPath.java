package com.gitee.qdbp.tools.sftp;

import java.io.File;
import java.io.FileFilter;
import java.io.FilenameFilter;
import java.io.Serializable;
import java.nio.file.Path;
import java.util.Date;
import com.gitee.qdbp.able.model.file.PathInfo;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * SFTP文件信息
 *
 * @author zhaohuihua
 * @version 20230311
 * @since 5.5.10
 */
public class SftpPath extends File implements PathInfo, Serializable {

    private static final long serialVersionUID = 5852748641005853109L;

    private final String fileName;
    private final String directory;
    private final String relativePath;
    private final String absolutePath;
    private long fileSize;
    private int permissions;
    private boolean isFile;
    private boolean isDirectory;
    private Date updateTime;

    public SftpPath(String directory, String relativePath) {
        super(directory, relativePath);
        this.directory = PathTools.formatPath(directory);
        this.relativePath = PathTools.formatPath(relativePath);
        this.absolutePath = PathTools.concat(this.directory, this.relativePath);
        this.fileName = PathTools.getFileName(StringTools.trimRight(relativePath, '/'));
    }

    @Override
    public String getDirectory() {
        return directory;
    }

    @Override
    public String getRelativePath() {
        return relativePath;
    }

    @Override
    public String getName() {
        return fileName;
    }

    public int getPermissions() {
        return permissions;
    }

    public void setPermissions(int permissions) {
        this.permissions = permissions;
    }

    @Override
    public boolean isFile() {
        return isFile;
    }

    protected void setIsFile(boolean isFile) {
        this.isFile = isFile;
    }

    @Override
    public boolean isDirectory() {
        return isDirectory;
    }

    protected void setIsDirectory(boolean isDirectory) {
        this.isDirectory = isDirectory;
    }

    @Override
    public long lastModified() {
        return this.updateTime == null ? -1 : this.updateTime.getTime();
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    protected void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String getParent() {
        String parent = PathTools.concat(true, absolutePath, "..");
        return parent.startsWith("..") ? null : parent;
    }

    @Override
    public SftpPath getParentFile() {
        return null;
    }

    @Override
    public String getPath() {
        return absolutePath;
    }

    @Override
    public boolean isAbsolute() {
        return true;
    }

    @Override
    public String getAbsolutePath() {
        return absolutePath;
    }

    @Override
    public SftpPath getAbsoluteFile() {
        return this;
    }

    @Override
    public String getCanonicalPath() {
        return absolutePath;
    }

    @Override
    public SftpPath getCanonicalFile() {
        return this;
    }

    @Override
    public boolean canRead() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canWrite() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isHidden() {
        // 输出json时会访问此方法
        // throw new UnsupportedOperationException();
        return false;
    }

    @Override
    public boolean exists() {
        return true;
    }

    @Override
    public long length() {
        return this.fileSize;
    }

    protected void setLength(long fileSize) {
        this.fileSize = fileSize;
    }

    @Override
    public int compareTo(File file) {
        return this.absolutePath.compareTo(file.getAbsolutePath());
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof SftpPath && compareTo((SftpPath) object) == 0;
    }

    @Override
    public int hashCode() {
        return this.absolutePath.hashCode();
    }

    @Override
    public String toString() {
        return this.absolutePath;
    }

    @Override
    public boolean createNewFile() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean delete() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void deleteOnExit() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String[] list() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String[] list(FilenameFilter filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public File[] listFiles() {
        throw new UnsupportedOperationException();
    }

    @Override
    public File[] listFiles(FilenameFilter filter) {
        throw new UnsupportedOperationException();
    }

    
    @Override
    public File[] listFiles( FileFilter filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean mkdir() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean mkdirs() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean renameTo(File dest) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setLastModified(long time) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setReadOnly() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setWritable(boolean writable, boolean ownerOnly) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setWritable(boolean writable) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setReadable(boolean readable, boolean ownerOnly) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setReadable(boolean readable) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setExecutable(boolean executable, boolean ownerOnly) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean setExecutable(boolean executable) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean canExecute() {
        return super.canExecute();
    }

    @Override
    public long getTotalSpace() {
        return -1;
    }

    @Override
    public long getFreeSpace() {
        return -1;
    }

    @Override
    public long getUsableSpace() {
        return -1;
    }

    @Override
    public Path toPath() {
        throw new UnsupportedOperationException();
    }
}
