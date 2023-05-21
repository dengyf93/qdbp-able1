package com.gitee.qdbp.tools.sftp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.matches.FileMatcher;
import com.gitee.qdbp.able.model.file.PathInfo;
import com.gitee.qdbp.tools.files.FileTools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpATTRS;
import com.jcraft.jsch.SftpException;

/**
 * SFTP操作类<br>
 * 注意: 以/开头的路径表示当前SFTP用户的根路径, 而不是系统的根路径
 *
 * @author zhaohuihua
 * @version 20230311
 * @since 5.5.10
 */
public class SftpChannel implements AutoCloseable {

    private final Session session;
    private final ChannelSftp channel;

    public SftpChannel(Session session, ChannelSftp channel) {
        this.session = session;
        this.channel = channel;
    }

    @Override
    public void close() {
        if (channel != null) {
            channel.disconnect();
        }
        if (session != null) {
            session.disconnect();
        }
    }

    /** 当前目录 **/
    public String pwd() {
        return doGetPwd(channel, this.home());
    }

    /** 返回SFTP根目录 (系统绝对路径) **/
    public String home() {
        return doGetHome(channel);
    }

    /** 返回SFTP根目录 (系统绝对路径) **/
    private static String doGetHome(ChannelSftp channel) {
        try {
            return channel.getHome();
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails("channel.getHome()");
        }
    }

    /** 当前目录 **/
    private static String doGetPwd(ChannelSftp channel, String home) {
        String pwd;
        try {
            pwd = channel.pwd();
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails("channel.pwd()");
        }
        if (pwd.equals(home)) {
            return "/";
        } else {
            return PathTools.concat("/", StringTools.removePrefix(pwd, home), "/");
        }
    }

    /**
     * 文件下载
     *
     * @param remotePath 远程文件路径: 既可以是文件名(下载当前目录下的文件), 也可以是全路径+文件名(根据绝对路径下载)
     * @return 返回文件流
     * @throws ServiceException 下载失败
     */
    public InputStream downloadFile(String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            // 拆分文件目录和文件名
            if (rp.endWithSlash) {
                throw new ServiceException(FileErrorCode.FILE_PATH_ERROR)
                        .setDetails("remotePath=" + rp.original);
            }

            // 下载文件
            try {
                return channel.get(rp.effectivePath());
            } catch (SftpException e) {
                throw new ServiceException(FileErrorCode.FILE_DOWNLOAD_ERROR, e)
                        .setDetails("remotePath=" + rp.original);
            }
        }
    }

    /**
     * 文件下载并保存到指定位置
     *
     * @param remotePath 远程文件路径: 既可以是文件名(下载当前目录下的文件), 也可以是全路径+文件名(根据绝对路径下载)
     * @param clientPath 本地文件路径: 既可以是文件目录(以/结尾,保存为远程文件名), 也可以是全路径+文件名(保存到绝对路径)
     * @return 实际保存路径
     * @throws ServiceException 下载失败<br>
     * FILE_DOWNLOAD_ERROR 文件下载失败<br>
     * FILE_SAVE_ERROR 文件保存失败
     */
    public String downloadSave(String remotePath, String clientPath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            // 拆分远程路径为文件目录和文件名
            if (rp.endWithSlash || rp.name == null) {
                throw new ServiceException(FileErrorCode.FILE_PATH_ERROR).setDetails("remotePath=" + rp);
            }
            // 拆分本地路径为文件目录和文件名
            ClientPath cp = ClientPath.of(clientPath);
            if (cp.endWithSlash) {
                cp = cp.enter(rp.name);
            }

            // 拼接路径
            // 判断目标文件是否存在
            SftpPath remoteFile = getFileInfo(rp);
            if (remoteFile == null || !remoteFile.isFile()) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails("remotePath=" + rp);
            }
            // 如果本地目录不存在则创建
            String savePath = cp.fullPathOnRoot();
            FileTools.mkdirsIfNotExists(savePath);
            try (OutputStream output = new FileOutputStream(savePath)) {
                // 下载文件并保存
                try {
                    channel.get(rp.effectivePath(), output);
                    return savePath;
                } catch (SftpException e) {
                    throw new ServiceException(FileErrorCode.FILE_DOWNLOAD_ERROR, e)
                            .setDetails("remotePath=" + rp);
                }
            } catch (IOException e) {
                throw new ServiceException(FileErrorCode.FILE_SAVE_ERROR, e).setDetails("clientPath=" + cp);
            }
        }
    }

    /**
     * 文件上传
     *
     * @param input 输入流
     * @param remotePath 远程文件路径: 既可以是文件名(上传到当前目录), 也可以是全路径+文件名(保存到绝对路径)
     */
    public void uploadFile(InputStream input, String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            if (rp.endWithSlash) {
                throw new ServiceException(FileErrorCode.FILE_PATH_ERROR).setDetails("remotePath=" + rp);
            }

            // 创建上传目录
            doMakeDirectory(rp.folder);

            // 文件上传
            try {
                channel.put(input, rp.effectivePath());
            } catch (SftpException e) {
                throw new ServiceException(FileErrorCode.FILE_UPLOAD_ERROR, e).setDetails("remotePath=" + rp);
            }
        }
    }

    /**
     * 文件上传 (保存到当前目录)
     *
     * @param clientPath 本地文件路径: 全路径+文件名
     */
    public void uploadFile(String clientPath) {
        uploadFile(clientPath, null);
    }

    /**
     * 文件上传
     *
     * @param clientPath 本地文件路径: 全路径+文件名
     * @param remotePath 远程文件路径: 既可以是文件目录(以/结尾,保存为本地文件名), 也可以是全路径+文件名(保存到绝对路径)
     */
    public void uploadFile(String clientPath, String remotePath) {
        // 拆分本地路径为文件目录和文件名
        ClientPath cp = ClientPath.of(clientPath);
        if (cp.endWithSlash || cp.name == null) {
            throw new ServiceException(FileErrorCode.FILE_PATH_ERROR).setDetails("clientPath=" + cp);
        }
        // 判断文件是否存在
        File clientFile = new File(cp.fullPathOnRoot());
        if (!clientFile.exists()) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND)
                    .setDetails("clientPath=" + cp);
        }
        if (clientFile.isDirectory()) {
            throw new ServiceException(FileErrorCode.FILE_PATH_ERROR)
                    .setDetails("clientPath=" + cp);
        }
        // 拆分远程路径为文件目录和文件名
        try (RemotePath rp = parseRemotePath(remotePath, cp.name)) {
            // 创建上传目录
            doMakeDirectory(rp.folder);

            // 文件上传
            try (InputStream input = new FileInputStream(clientFile)) {
                try {
                    channel.put(input, rp.effectivePath());
                } catch (SftpException e) {
                    throw new ServiceException(FileErrorCode.FILE_UPLOAD_ERROR, e).setDetails("remotePath=" + rp);
                }
            } catch (IOException e) {
                throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails("clientPath=" + cp);
            }
        }
    }

    private RemotePath parseRemotePath(String remotePath, String clientFileName) {
        RemotePath rp;
        if (VerifyTools.isBlank(remotePath)) {
            rp = RemotePath.of(channel, clientFileName);
        } else {
            rp = RemotePath.of(channel, remotePath);
            if (rp.endWithSlash) {
                rp = rp.enter(clientFileName);
            }
        }
        return rp;
    }

    private boolean isFileNotFound(SftpException e) {
        String message = e.getMessage().toLowerCase();
        return message.contains("no such") || message.contains("not found") || message.contains("not find");
    }

    public PathInfo info(String remotePath) {
        return getFileInfo(RemotePath.of(channel, remotePath));
    }

    private SftpPath getFileInfo(RemotePath rp) {
        try {
            SftpATTRS attrs = channel.lstat(rp.effectivePath());
            return newSftpFile(rp, attrs);
        } catch (SftpException e) {
            if (isFileNotFound(e)) {
                return null;
            } else {
                throw new ServiceException(FileErrorCode.FILE_HANDLE_ERROR, e)
                        .setDetails("remotePath=" + rp);
            }
        }
    }

    /**
     * 判断指定的文件或目录是否存在
     *
     * @param remotePath 远程文件路径: 可以是相对路径文件名/相对路径目录/绝对路径文件名/绝对路径目录
     * @return 是否存在
     */
    public boolean exists(String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            try {
                SftpATTRS attrs = channel.lstat(rp.effectivePath());
                return attrs != null;
            } catch (SftpException e) {
                if (isFileNotFound(e)) {
                    return false;
                } else {
                    throw new ServiceException(FileErrorCode.FILE_HANDLE_ERROR, e).setDetails("remotePath=" + rp);
                }
            }
        }
    }

    /**
     * 判断指定路径是不是文件
     *
     * @param remotePath 远程文件路径: 可以是相对路径文件名/相对路径目录/绝对路径文件名/绝对路径目录
     * @return 是否存在
     */
    public boolean isFile(String remotePath) {
        return !isDirectory(remotePath);
    }

    /**
     * 判断指定路径是不是目录
     *
     * @param remotePath 远程文件路径: 可以是相对路径文件名/相对路径目录/绝对路径文件名/绝对路径目录
     * @return 是否存在
     */
    public boolean isDirectory(String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            try {
                SftpATTRS attrs = channel.lstat(rp.effectivePath());
                return attrs.isDir() || attrs.isLink();
            } catch (SftpException e) {
                if (isFileNotFound(e)) {
                    return false;
                } else {
                    throw new ServiceException(FileErrorCode.FILE_HANDLE_ERROR, e).setDetails("remotePath=" + rp);
                }
            }
        }
    }

    public void mkdir(String remotePath) {
        makeDirectory(remotePath);
    }

    public void makeDirectory(String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            doMakeDirectory(rp.effectivePath());
        }
    }

    private void doMakeDirectory(String remoteFolder) {
        if (VerifyTools.isBlank(remoteFolder)) {
            return;
        }
        List<String> names = StringTools.splits(remoteFolder, '/');
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            if (VerifyTools.isBlank(name)) {
                continue;
            }
            String path = ConvertTools.joinToString(names.subList(0, i + 1), '/');
            // 判断是否存在
            SftpATTRS attrs = null;
            try {
                attrs = channel.lstat(path);
            } catch (SftpException ignore) {
            }
            if (attrs != null) {
                if (attrs.isDir() || attrs.isLink()) {
                    continue;
                } else {
                    throw new ServiceException(FileErrorCode.FILE_PATH_ERROR).setDetails("remoteFolder=" + path);
                }
            }
            // 创建目录
            try {
                channel.mkdir(path);
            } catch (SftpException e) {
                throw new ServiceException(FileErrorCode.FILE_HANDLE_ERROR, e).setDetails("remoteFolder=" + path);
            }
        }
    }

    public void cd(String remoteFolder) {
        doChangeDirectory(channel, remoteFolder);
    }

    public void toHome() {
        String remoteFolder = this.home();
        try {
            channel.cd(remoteFolder);
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_PATH_ERROR, e)
                    .setDetails("remoteFolder=" + remoteFolder);
        }
    }

    private static void doChangeDirectory(ChannelSftp channel, String remoteFolder) {
        if (VerifyTools.isBlank(remoteFolder)) {
            return;
        }
        // 如果是绝对路径, 先跳转至home目录, 再按相对路径处理
        String relativeFolder = remoteFolder;
        if (PathTools.isAbsolutePath(remoteFolder)) {
            doChangeToHome(channel);
            relativeFolder = StringTools.trimLeft(remoteFolder, '/');
        }
        try {
            channel.cd(relativeFolder);
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_PATH_ERROR, e).setDetails("remoteFolder=" + remoteFolder);
        }
    }

    private static void doChangeToHome(ChannelSftp channel) {
        String home = doGetHome(channel);
        try {
            channel.cd(home);
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_PATH_ERROR, e).setDetails("remoteFolder=/");
        }
    }

    /**
     * 列出指定目录下所有文件
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @return 文件列表
     */
    public List<PathInfo> listFiles(String remotePath) {
        return listFiles(remotePath, null);
    }

    /**
     * 列出指定目录下所有文件
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @param matcher 过滤条件
     * @return 文件列表
     */
    public List<PathInfo> listFiles(String remotePath, FileMatcher matcher) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            List<PathInfo> paths = doScanPaths(rp, 1, false);
            return matcher == null ? paths : filterPaths(paths, matcher);
        }
    }

    /**
     * 递归扫描指定目录下所有文件或目录
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @return 文件列表
     */
    public List<PathInfo> scanFiles(String remotePath) {
        return scanFiles(remotePath, null);
    }

    /**
     * 递归扫描指定目录下所有文件
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @param matcher 过滤条件
     * @return 文件列表
     */
    public List<PathInfo> scanFiles(String remotePath, FileMatcher matcher) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            List<PathInfo> paths = doScanPaths(rp, 1, true);
            return matcher == null ? paths : filterPaths(paths, matcher);
        }
    }

    /**
     * 列出指定目录下所有文件或目录
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @return 文件列表
     */
    public List<PathInfo> listPaths(String remotePath) {
        return listPaths(remotePath, null);
    }

    /**
     * 列出指定目录下所有文件或目录
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @param matcher 过滤条件
     * @return 文件列表
     */
    public List<PathInfo> listPaths(String remotePath, FileMatcher matcher) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            List<PathInfo> paths = doScanPaths(rp, 0, false);
            return matcher == null ? paths : filterPaths(paths, matcher);
        }
    }

    /**
     * 递归扫描指定目录下所有文件或目录
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @return 文件列表
     */
    public List<PathInfo> scanPaths(String remotePath) {
        return scanPaths(remotePath, null);
    }

    /**
     * 递归扫描指定目录下所有文件或目录
     *
     * @param remotePath 远程文件路径: 既可以是目录名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @param matcher 过滤条件
     * @return 文件列表
     */
    public List<PathInfo> scanPaths(String remotePath, FileMatcher matcher) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            List<PathInfo> paths = doScanPaths(rp, 0, true);
            return matcher == null ? paths : filterPaths(paths, matcher);
        }
    }

    private List<PathInfo> filterPaths(List<PathInfo> paths, FileMatcher matcher) {
        List<PathInfo> result = new ArrayList<>();
        for (PathInfo path : paths) {
            if (path instanceof SftpPath) {
                SftpPath file = (SftpPath) path;
                if (matcher.matches(file)) {
                    result.add(file);
                }
            }
        }
        return result;
    }

    // fileType: 0=全部|1=文件|2=目录
    private List<PathInfo> doScanPaths(RemotePath rp, int fileType, boolean recursive) {
        Vector<?> vector;
        try {
            vector = channel.ls(VerifyTools.nvl(rp.effectivePath(), "."));
        } catch (SftpException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails("remotePath=" + rp);
        }
        List<PathInfo> result = new ArrayList<>();
        for (Object item : vector) {
            ChannelSftp.LsEntry entry = (ChannelSftp.LsEntry) item;
            String fileName = entry.getFilename();
            if (".".equals(fileName) || "..".equals(fileName)) {
                continue;
            }
            // 判断是文件还是目录
            boolean isDirectory = isDirectory(entry.getAttrs());
            // 判断文件类型是否匹配
            boolean matches;
            if (isDirectory) {
                matches = fileType == 0 || fileType == 2;
            } else {
                matches = fileType == 0 || fileType == 1;
            }
            // 下级对象
            RemotePath next = rp.enter(fileName + (isDirectory ? "/" : ""));
            // 文件类型匹配则加入结果集
            if (matches) {
                SftpPath file = newSftpFile(next, entry.getAttrs());
                result.add(file);
            }
            // 递归且是目录则继续处理下级对象
            if (recursive && isDirectory) {
                result.addAll(doScanPaths(next, fileType, true));
            }
        }
        return result;
    }

    private SftpPath newSftpFile(BasePath path, SftpATTRS attrs) {
        String directory = path.invisiblePath();
        String relativePath = path.effectivePath();

        SftpPath file = new SftpPath(directory, relativePath);
        if (attrs != null) {
            boolean isDirectory = isDirectory(attrs);
            file.setIsFile(!isDirectory);
            file.setIsDirectory(isDirectory);
            file.setLength(attrs.getSize());
            file.setPermissions(attrs.getPermissions());
            file.setUpdateTime(new Date(attrs.getMTime() * 1000L));
        }
        return file;
    }

    private boolean isDirectory(SftpATTRS attrs) {
        if (attrs == null) {
            return false;
        } else {
            return attrs.isDir() || attrs.isLink();
        }
    }

    /**
     * 文件重命名
     *
     * @param remotePath 远程文件路径: 既可以是文件名(当前目录), 也可以是全路径+文件名(绝对路径)
     * @param newName 新文件名
     */
    public void rename(String remotePath, String newName) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            try {
                channel.rename(rp.effectivePath(), newName);
            } catch (SftpException e) {
                throw new ServiceException(FileErrorCode.FILE_RENAME_ERROR, e)
                        .setDetails("remotePath={}, newName={}", rp, newName);
            }
        }
    }

    /**
     * 删除文件
     *
     * @param remotePath 远程文件路径: 既可以是文件名(当前目录), 也可以是全路径+文件名(绝对路径)
     */
    public boolean deleteFile(String remotePath) {
        try (RemotePath rp = RemotePath.of(channel, remotePath)) {
            // 判断目标文件是否存在
            SftpPath remoteFile = getFileInfo(rp);
            if (remoteFile == null || !remoteFile.isFile()) {
                throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails("remotePath=" + rp.original);
            }

            try {
                channel.rm(rp.effectivePath());
                return true;
            } catch (SftpException e) {
                throw new ServiceException(FileErrorCode.FILE_DELETE_ERROR, e).setDetails("remotePath=" + rp);
            }
        }
    }

    /**
     * 规范远程路径, 将远程路径统一切分为/home/pwd/folder/name共4个部分<br>
     * home = SFTP的home目录<br>
     * pwd = 当前所在路径; 如果传入的是以/开头的绝对路径, 此部分为空<br>
     * folder = 入参的目录部分; 如果传入的是文件名, 此部分为空<br>
     * name = 入参的文件名部分; 如果传入的是以/结尾的目录, 此部分也取目录的最后一段, 但isDirectory=true<br>
     */
    protected static class BasePath {
        protected final String original;
        protected final String home;
        protected final String pwd;
        protected final String folder;
        protected final String name;
        /** 入参是不是以/结尾 (如果明确以/结尾就是目录, 不是/结尾有可能是文件也有可能是目录) **/
        protected final boolean endWithSlash;

        protected BasePath(String original, String home, String pwd, String folder, String name,
                boolean endWithSlash) {
            this.original = original;
            this.home = VerifyTools.isBlank(home) ? null : home;
            this.pwd = trimPath(pwd);
            this.folder = trimPath(folder);
            this.name = trimPath(name);
            this.endWithSlash = endWithSlash;
        }

        /** 相对于根目录的地址, 即全路径, 返回 /home/pwd/folder/name **/
        public String fullPathOnRoot() {
            return PathTools.concat(home, pwd, folder, name, endWithSlash ? "/" : "");
        }

        /** 相对于Home目录的地址, 返回 pwd/folder/name **/
        public String fullPathOnHome() {
            return PathTools.concat(pwd, folder, name, endWithSlash ? "/" : "");
        }

        /** 相对于根目录的地址, 即全路径, 返回 /home/pwd/folder/ **/
        public String folderOnRoot() {
            return PathTools.concat(home, pwd, folder, "/");
        }

        /** 相对于Home目录的地址, 返回 /pwd/folder/ **/
        public String folderOnHome() {
            return PathTools.concat(pwd, folder, "/");
        }

        /** 隐含目录, 不是参数传入的前缀路径 **/
        public String invisiblePath() {
            return PathTools.concat(home, pwd, "/");
        }

        /** 有效路径, 参数传入的路径 **/
        public String effectivePath() {
            return PathTools.concat(folder, name, endWithSlash ? "/" : "");
        }

        private static String trimPath(String path) {
            if (VerifyTools.isBlank(path)) {
                return null;
            } else {
                return StringTools.trimLeft(path, '/');
            }
        }

        protected static KeyString splitFolderAndName(String path) {
            if (VerifyTools.isBlank(path)) {
                return new KeyString();
            }
            String tempPath = StringTools.trimRight(path, '/');
            String folder;
            String name;
            if (tempPath.indexOf('/') < 0) {
                folder = null;
                name = tempPath;
            } else {
                folder = PathTools.removeFileName(tempPath);
                name = PathTools.getFileName(tempPath);
            }
            return new KeyString(folder, name);
        }
    }

    protected static class ClientPath extends BasePath {

        protected ClientPath(String original, String home, String pwd, String folder, String name,
                boolean endWithSlash) {
            super(original, home, pwd, folder, name, endWithSlash);
        }

        /** 进入下级路径 **/
        public ClientPath enter(String path) {
            boolean endWithSlash = path.charAt(path.length() - 1) == '/';
            String original = PathTools.concat(this.original, path);
            KeyString temp = splitFolderAndName(path);
            String folder = PathTools.concat(this.folder, this.name, temp.getKey());
            String name = temp.getValue();
            return new ClientPath(original, home, pwd, folder, name, endWithSlash);
        }

        @Override
        public String toString() {
            return fullPathOnRoot();
        }

        public static ClientPath of(String path) {
            VerifyTools.requireNotBlank(path, "path");
            String formatted = (".".equals(path) || "./".equals(path)) ? path : PathTools.formatPath(path);
            boolean isAbsolute = formatted.length() > 0 && PathTools.isAbsolutePath(formatted);
            boolean endWithSlash = formatted.length() > 0 && formatted.charAt(formatted.length() - 1) == '/';

            String home;
            if (formatted.startsWith("/")) {
                String osName = System.getProperty("os.name");
                if (osName != null && osName.startsWith("Windows")) {
                    home = PathTools.formatPath(new File("/").getAbsolutePath());
                } else {
                    home = "/";
                }
                formatted = formatted.substring(1);
            } else if (isAbsolute) {
                // D:/home/file-center/ 拆分为 D:/ 和 home/file-center/
                int index = formatted.indexOf('/');
                home = formatted.substring(0, index + 1);
                formatted = formatted.substring(index + 1);
            } else {
                home = PathTools.formatPath(new File("./").getAbsolutePath());
            }

            KeyString temp = splitFolderAndName(formatted);
            String folder = temp.getKey();
            String name = temp.getValue();
            return new ClientPath(path, home, null, folder, name, endWithSlash);
        }
    }

    protected static class RemotePath extends BasePath implements AutoCloseable {

        private final ChannelSftp channel;
        private final String oldPwd;

        protected RemotePath(ChannelSftp channel, String oldPwd,
                String original, String home, String pwd, String folder, String name, boolean endWithSlash) {
            super(original, home, pwd, folder, name, endWithSlash);
            this.channel = channel;
            this.oldPwd = oldPwd;
            if (oldPwd != null && !"/".equals(oldPwd)) {
                doChangeToHome(channel);
            }
        }

        /** 进入下级路径 **/
        public RemotePath enter(String path) {
            boolean endWithSlash = path.charAt(path.length() - 1) == '/';
            String original = PathTools.concat(this.original, path);
            KeyString temp = splitFolderAndName(path);
            String folder = PathTools.concat(this.folder, this.name, temp.getKey());
            String name = temp.getValue();
            return new RemotePath(channel, null, original, home, pwd, folder, name, endWithSlash);
        }

        @Override
        public void close() {
            if (oldPwd != null && !"/".equals(oldPwd)) {
                doChangeDirectory(channel, oldPwd);
            }
        }

        @Override
        public String toString() {
            return new StringBuilder("{")
                    .append("realPath:").append(effectivePath()).append(",")
                    .append("original:").append(original).append(",")
                    .append("absolute:").append(fullPathOnRoot()).append("}")
                    .toString();
        }

        public static RemotePath of(ChannelSftp channel, String path) {
            VerifyTools.requireNotBlank(path, "path");

            String formatted = (".".equals(path) || "./".equals(path)) ? path : PathTools.formatPath(path);
            boolean isAbsolute = formatted.length() > 0 && formatted.charAt(0) == '/';
            boolean endWithSlash = formatted.length() > 0 && formatted.charAt(formatted.length() - 1) == '/';
            String home = doGetHome(channel);
            String pwd = doGetPwd(channel, home);
            String pathPwd = isAbsolute ? null : pwd;
            String oldPwd = isAbsolute ? pwd : null;

            KeyString temp = splitFolderAndName(formatted);
            String folder = temp.getKey();
            String name = temp.getValue();
            return new RemotePath(channel, oldPwd, path, home, pathPwd, folder, name, endWithSlash);
        }
    }
}
