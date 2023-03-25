package com.gitee.qdbp.tools.sftp;

import java.nio.charset.StandardCharsets;
import java.util.Properties;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.VerifyTools;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

/**
 * SFTP工具类
 *
 * @author zhaohuihua
 * @version 20230310
 * @since 5.5.10
 */
public class SftpClient {

    private final String host;
    private final int port;
    private final String account;
    private final byte[] password;

    public static Builder builder() {
        return new Builder();
    }

    public SftpClient(String host, int port) {
        this(host, port, null, null);
    }

    private SftpClient(String host, int port, String account, byte[] password) {
        VerifyTools.requireNotBlank(host, "host");
        this.host = host;
        this.port = port;
        this.account = account;
        this.password = password;
    }

    public SftpChannel connect() {
        JSch jsch = new JSch();
        Session session;
        try {
            session = jsch.getSession(account, host, port);
        } catch (JSchException e) {
            throw new ServiceException(ResultCode.REMOTE_SERVICE_ERROR, e)
                    .setDetails("sftp --> {}:{}", host, port);
        }

        if (password != null) {
            session.setPassword(password);
        }

        Properties sshConfig = new Properties();
        // ssh会把每个访问过的主机公钥记录在~/.ssh/known_hosts
        // 当下次访问相同主机时, OpensSSH会核对公钥
        // 如果公钥不同, ssh会发出警告, 以避免受到DNSHijack之类的攻击
        // 设置StrictHostKeyChecking=no关闭该警告
        sshConfig.put("StrictHostKeyChecking", "no");
        session.setConfig(sshConfig);
        try {
            session.connect();
        } catch (JSchException e) {
            session.disconnect();
            throw new ServiceException(ResultCode.REMOTE_SERVICE_ERROR, e)
                    .setDetails("sftp --> {}:{}", host, port);
        }

        Channel channel;
        try {
            channel = session.openChannel("sftp");
        } catch (JSchException e) {
            session.disconnect();
            throw new ServiceException(ResultCode.REMOTE_SERVICE_ERROR, e)
                    .setDetails("sftp --> {}:{}", host, port);
        }
        try {
            channel.connect();
        } catch (JSchException e) {
            session.disconnect();
            channel.disconnect();
            throw new ServiceException(ResultCode.REMOTE_SERVICE_ERROR, e)
                    .setDetails("sftp --> {}:{}", host, port);
        }

        return new SftpChannel(session, (ChannelSftp) channel);
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getAccount() { return account; }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(account)) {
            buffer.append(account).append('@');
        }
        buffer.append(host);
        buffer.append(':').append(port);
        return buffer.toString();
    }

    public static class Builder {

        private String host;
        private int port = 22;
        private String account;
        private byte[] password;

        protected Builder() {
        }

        public Builder host(String host) {
            this.host = host;
            return this;
        }

        public Builder port(int port) {
            this.port = port;
            return this;
        }

        public Builder account(String account) {
            this.account = account;
            return this;
        }

        public Builder password(byte[] password) {
            this.password = password;
            return this;
        }

        public Builder password(String password) {
            if (VerifyTools.isBlank(password)) {
                this.password = null;
            } else {
                this.password = password.getBytes(StandardCharsets.UTF_8);
            }
            return this;
        }

        public SftpClient build() {
            VerifyTools.requireNotBlank(host, "host");
            return new SftpClient(host, port, account, password);
        }
    }
}

