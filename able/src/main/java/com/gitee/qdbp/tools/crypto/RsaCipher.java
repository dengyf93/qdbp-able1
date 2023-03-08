package com.gitee.qdbp.tools.crypto;

import java.security.KeyPair;
import com.gitee.qdbp.tools.codec.bytes.ByteCodec;
import com.gitee.qdbp.tools.codec.bytes.HexCodec;
import com.gitee.qdbp.tools.codec.bytes.TextCodec;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * RSA加解密实例
 *
 * @author zhaohuihua
 * @version 191228
 */
public class RsaCipher implements CipherService {

    private final Options o;

    public static Builder builder() {
        return new Builder();
    }

    protected RsaCipher(Options options) {
        this.o = options;
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(int keySize) {
        this(keySize, HexCodec.INSTANCE);
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(int keySize, ByteCodec byteCodec) {
        this(newOptions(RsaTools.generateKeyPair(keySize), byteCodec));
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(String publicKey, String privateKey) {
        this(publicKey, privateKey, HexCodec.INSTANCE);
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(String publicKey, String privateKey, ByteCodec byteCodec) {
        this(newOptions(publicKey, privateKey, byteCodec));
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(byte[] publicKey, byte[] privateKey) {
        this(publicKey, privateKey, HexCodec.INSTANCE);
    }

    /**
     * 构造函数
     *
     * @deprecated 改为 {@linkplain RsaCipher#builder()}
     */
    @Deprecated
    public RsaCipher(byte[] publicKey, byte[] privateKey, ByteCodec byteCodec) {
        this(newOptions(publicKey, privateKey, byteCodec));
    }

    protected static Options newOptions(KeyPair keyPair, ByteCodec byteCodec) {
        Options o = new Options();
        o.byteCodec = byteCodec;
        o.publicKey = keyPair.getPublic().getEncoded();
        o.privateKey = keyPair.getPrivate().getEncoded();
        return o;
    }

    protected static Options newOptions(String publicKey, String privateKey, ByteCodec byteCodec) {
        Options o = new Options();
        o.byteCodec = byteCodec;
        o.publicKey = byteCodec.decode(publicKey);
        o.privateKey = byteCodec.decode(privateKey);
        return o;
    }

    private static Options newOptions(byte[] publicKey, byte[] privateKey, ByteCodec byteCodec) {
        Options o = new Options();
        o.byteCodec = byteCodec;
        o.publicKey = publicKey;
        o.privateKey = privateKey;
        return o;
    }

    public Options options() {
        return o;
    }

    /**
     * 获取公钥
     *
     * @deprecated 改为 options().getPublicKey() {@link Options#getPublicKey()}
     */
    @Deprecated
    public String getPublicKey() {
        return o.publicKey == null ? null : o.byteCodec.encode(o.publicKey);
    }

    /**
     * 获取私钥
     *
     * @deprecated 改为 options().getPrivateKey() {@link Options#getPrivateKey()}
     */
    @Deprecated
    public String getPrivateKey() {
        return o.privateKey == null ? null : o.byteCodec.encode(o.privateKey);
    }

    /**
     * 加密, 使用公钥加密
     *
     * @param plaintext 待加密的明文
     * @return 加密后的密文
     */
    @Override
    public String encrypt(String plaintext) {
        VerifyTools.requireNonNull(plaintext, "plaintext");
        if (o.publicKey == null) {
            throw new IllegalStateException("PublicKey not configured");
        }
        byte[] input = o.textCodec.decode(plaintext);
        byte[] output = RsaTools.encrypt(input, o.publicKey);
        return o.byteCodec.encode(output);
    }

    /**
     * 加密, 使用公钥加密
     *
     * @param plaintext 待加密的明文
     * @return 加密后的密文
     */
    @Override
    public byte[] encrypt(byte[] plaintext) {
        VerifyTools.requireNonNull(plaintext, "plaintext");
        if (o.publicKey == null) {
            throw new IllegalStateException("PublicKey not configured");
        }
        return RsaTools.encrypt(plaintext, o.publicKey);
    }

    /**
     * 解密, 使用私钥解密
     *
     * @param ciphertext 待解密的密文
     * @return 解密后的明文
     */
    @Override
    public String decrypt(String ciphertext) {
        VerifyTools.requireNonNull(ciphertext, "ciphertext");
        if (o.privateKey == null) {
            throw new IllegalStateException("PrivateKey not configured");
        }
        byte[] input = o.byteCodec.decode(ciphertext);
        byte[] output = RsaTools.decrypt(input, o.privateKey);
        return o.textCodec.encode(output);
    }

    /**
     * 解密, 使用私钥解密
     *
     * @param ciphertext 待解密的密文
     * @return 解密后的明文
     */
    @Override
    public byte[] decrypt(byte[] ciphertext) {
        VerifyTools.requireNonNull(ciphertext, "ciphertext");
        if (o.privateKey == null) {
            throw new IllegalStateException("PrivateKey not configured");
        }
        return RsaTools.decrypt(ciphertext, o.privateKey);
    }


    public static class Options {
        /** 输入输出文本的编解码方式 **/
        private TextCodec textCodec = TextCodec.UTF8;
        /** 输入输出Byte的编解码方式 **/
        private ByteCodec byteCodec = HexCodec.INSTANCE;
        /** 私钥 **/
        private byte[] privateKey;
        /** 公钥 **/
        private byte[] publicKey;

        /** 输入输出文本的编解码方式 **/
        public TextCodec getTextCodec() {
            return textCodec;
        }

        /** 输入输出Byte的编解码方式 **/
        public ByteCodec getByteCodec() {
            return byteCodec;
        }

        /** 公钥 **/
        public byte[] getPublicBytes() {
            return publicKey;
        }

        /** 私钥 **/
        public byte[] getPrivateBytes() {
            return privateKey;
        }

        /** 公钥 **/
        public String getPublicKey() {
            return publicKey == null ? null : byteCodec.encode(publicKey);
        }

        /** 私钥 **/
        public String getPrivateKey() {
            return privateKey == null ? null : byteCodec.encode(privateKey);
        }

        /** 公钥 **/
        public String getPublicKey(ByteCodec byteCodec) {
            return publicKey == null ? null : byteCodec.encode(publicKey);
        }

        /** 私钥 **/
        public String getPrivateKey(ByteCodec byteCodec) {
            return privateKey == null ? null : byteCodec.encode(privateKey);
        }
    }

    public static class Builder {

        private final Options o = new Options();

        /** 输入输出文本的编解码方式 **/
        public Builder textCodec(TextCodec textCodec) {
            VerifyTools.requireNonNull(textCodec, "textCodec");
            this.o.textCodec = textCodec;
            return this;
        }

        /** 输入输出Byte的编解码方式 **/
        public Builder byteCodec(ByteCodec byteCodec) {
            VerifyTools.requireNonNull(byteCodec, "byteCodec");
            this.o.byteCodec = byteCodec;
            return this;
        }

        /** 生成1024位随机密钥 **/
        public Builder generateKey() {
            KeyPair keyPair = RsaTools.generateKeyPair();
            this.o.privateKey = keyPair.getPrivate().getEncoded();
            this.o.publicKey = keyPair.getPublic().getEncoded();
            return this;
        }

        /** 生成指定长度的随机密钥 **/
        public Builder generateKey(int keySize) {
            KeyPair keyPair = RsaTools.generateKeyPair(keySize);
            this.o.privateKey = keyPair.getPrivate().getEncoded();
            this.o.publicKey = keyPair.getPublic().getEncoded();
            return this;
        }

        /** 密钥字符串 **/
        public Builder secretKey(byte[] publicKey, byte[] privateKey) {
            VerifyTools.requireNonNull(publicKey, "publicKey");
            VerifyTools.requireNonNull(privateKey, "privateKey");
            this.o.publicKey = publicKey;
            this.o.privateKey = privateKey;
            return this;
        }

        /** 密钥字符串 **/
        public Builder secretKey(String publicKey, String privateKey, ByteCodec keyCodec) {
            VerifyTools.requireNotBlank(publicKey, "publicKey");
            VerifyTools.requireNotBlank(privateKey, "privateKey");
            VerifyTools.requireNonNull(keyCodec, "keyCodec");
            return secretKey(keyCodec.decode(publicKey), keyCodec.decode(privateKey));
        }

        /** 公钥字符串 (只做加密可以只设公钥) **/
        public Builder publicKey(byte[] publicKey) {
            VerifyTools.requireNonNull(publicKey, "publicKey");
            this.o.publicKey = publicKey;
            return this;
        }

        /** 公钥字符串 (只做加密可以只设公钥) **/
        public Builder publicKey(String publicKey, ByteCodec keyCodec) {
            VerifyTools.requireNotBlank(publicKey, "publicKey");
            VerifyTools.requireNonNull(keyCodec, "keyCodec");
            this.o.publicKey = keyCodec.decode(publicKey);
            return this;
        }

        /** 私钥字符串 (只做解密可以只设私钥) **/
        public Builder privateKey(byte[] privateKey) {
            VerifyTools.requireNotBlank(privateKey, "privateKey");
            this.o.privateKey = privateKey;
            return this;
        }

        /** 私钥字符串 (只做解密可以只设私钥) **/
        public Builder privateKey(String privateKey, ByteCodec keyCodec) {
            VerifyTools.requireNotBlank(privateKey, "privateKey");
            VerifyTools.requireNonNull(keyCodec, "keyCodec");
            this.o.privateKey = keyCodec.decode(privateKey);
            return this;
        }

        public RsaCipher build() {
            return new RsaCipher(o);
        }
    }
}
