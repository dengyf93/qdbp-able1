package com.gitee.qdbp.tools.crypto;

import javax.crypto.SecretKey;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.codec.bytes.ByteCodec;
import com.gitee.qdbp.tools.codec.bytes.HexCodec;
import com.gitee.qdbp.tools.codec.bytes.TextCodec;
import com.gitee.qdbp.tools.utils.RandomTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * AES加解密实例
 *
 * @author zhaohuihua
 * @version 20200510
 */
public class AesCipher {

    public static Builder builder() {
        return new Builder();
    }

    /** 生成安全密钥 **/
    public static byte[] generateSecretKey() {
        return AesTools.generateSecretKey();
    }

    /** 生成随机CBC初始向量 **/
    public static byte[] generateCbcInitVector() {
        return AesTools.generateCbcInitVector();
    }

    private static class Options {
        /** 输入输出文本的编解码方式 **/
        private TextCodec textCodec = TextCodec.UTF8;
        /** 输入输出Byte的编解码方式 **/
        private ByteCodec byteCodec = HexCodec.INSTANCE;
        /** 密钥对象 **/
        private SecretKey secretKey;
        /** 填充方式, 默认为 PKCS5Padding **/
        private String padding;
        /** 增加几位随机字符参与加密 **/
        private int randomChars;
    }

    public static class Builder {

        private final Options options = new Options();

        /** 输入输出文本的编解码方式 **/
        public Builder textCodec(TextCodec textCodec) {
            this.options.textCodec = textCodec;
            return this;
        }

        /** 输入输出Byte的编解码方式 **/
        public Builder byteCodec(ByteCodec byteCodec) {
            this.options.byteCodec = byteCodec;
            return this;
        }

        /** 密码字符串 **/
        public Builder secretKey(String stringKey) {
            return secretKey(stringKey, TextCodec.UTF8, true);
        }

        /** 密码字符串 **/
        public Builder secretKey(String stringKey, ByteCodec keyCodec) {
            // TextCodec相当于string.getBytes(), 即表明密钥是字符串, 长度一般不符合要求
            // HexCodec/Base64Codec/Base58Codec, 一般说明密钥是byte[]
            boolean keyPadding = keyCodec instanceof TextCodec;
            return secretKey(stringKey, keyCodec, keyPadding);
        }

        /** 密码字符串 **/
        public Builder secretKey(String stringKey, ByteCodec keyCodec, boolean keyPadding) {
            this.options.secretKey = AesTools.generateSecretKey(keyCodec.decode(stringKey), keyPadding);
            return this;
        }

        /** 密码Bytes, 长度必须为16/24/32 **/
        public Builder secretKey(byte[] secretKey) {
            return secretKey(secretKey, false);
        }

        /** 密码Bytes, 长度不限 **/
        public Builder secretKey(byte[] secretKey, boolean keyPadding) {
            this.options.secretKey = AesTools.generateSecretKey(secretKey, keyPadding);
            return this;
        }

        /** 密钥对象 **/
        public Builder secretKey(SecretKey secretKey) {
            this.options.secretKey = secretKey;
            return this;
        }

        /** 填充方式, 默认为 PKCS5Padding **/
        public Builder padding(String padding) {
            this.options.padding = padding;
            return this;
        }

        /** 增加几位随机字符参与加密 **/
        public Builder randomChars(int randomChars) {
            this.options.randomChars = randomChars;
            return this;
        }

        public EcbCipher buildEcbCipher() {
            return new EcbCipher(options);
        }

        public CbcDefault buildCbcCipher() {
            return new CbcDefault(options);
        }
    }

    /** 默认CbcCipher, 固定使用0作为初始向量 **/
    public static class CbcDefault extends BaseCipher {

        private CbcDefault(Options options) {
            super(options);
        }

        /** 使用随机初始向量 **/
        public CbcCipher initVector() {
            byte[] initVector = generateCbcInitVector();
            return new CbcCipher(options, initVector);
        }

        /** 使用指定的初始向量 (长度必须为16位) **/
        public CbcCipher initVector(byte[] initVector) {
            return new CbcCipher(options, initVector);
        }

        /** 使用字符串初始向量 (长度必须为16位) **/
        public CbcCipher initVector(String stringKey) {
            byte[] initVector = TextCodec.UTF8.decode(stringKey);
            return new CbcCipher(options, initVector);
        }

        /** 使用字符串初始向量 (解析为byte[]后长度必须为16位) **/
        public CbcCipher initVector(String stringKey, ByteCodec keyCodec) {
            byte[] initVector = keyCodec.decode(stringKey);
            return new CbcCipher(options, initVector);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            byte[] initVector = new byte[16];
            return AesTools.cbcEncrypt(plaintext, initVector, options.padding, options.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            byte[] initVector = new byte[16];
            return AesTools.cbcDecrypt(ciphertext, initVector, options.padding, options.secretKey);
        }
    }

    /** AES/CBC加密解密类 **/
    public static class CbcCipher extends BaseCipher {

        private final byte[] initVector;

        private CbcCipher(Options options, byte[] initVector) {
            super(options);
            this.initVector = initVector;
        }

        public String getInitVector() {
            return options.byteCodec.encode(initVector);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            return AesTools.cbcEncrypt(plaintext, initVector, options.padding, options.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            return AesTools.cbcDecrypt(ciphertext, initVector, options.padding, options.secretKey);
        }
    }

    /** AES/ECB加密解密类 **/
    public static class EcbCipher extends BaseCipher {

        private EcbCipher(Options options) {
            super(options);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            return AesTools.ecbEncrypt(plaintext, options.padding, options.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            return AesTools.ecbDecrypt(ciphertext, options.padding, options.secretKey);
        }
    }

    private static abstract class BaseCipher implements CipherService {

        protected final Options options;

        private BaseCipher(Options options) {
            this.options = options;
        }

        protected abstract byte[] doEncrypt(byte[] plaintext);

        protected abstract byte[] doDecrypt(byte[] ciphertext);

        /**
         * 加密, 使用密钥加密
         *
         * @param plaintext 待加密的明文
         * @return 加密后的密文
         */
        @Override
        public String encrypt(String plaintext) {
            if (options.secretKey == null) {
                throw new ServiceException(ResultCode.PARAMETER_IS_REQUIRED).setDetails("secretKey must not be null.");
            }
            VerifyTools.requireNonNull(plaintext, "plaintext");
            String text = plaintext;
            int randomChars = options.randomChars;
            if (randomChars > 0) {
                text = RandomTools.generateString(randomChars) + plaintext + RandomTools.generateString(randomChars);
            }
            byte[] input = options.textCodec.decode(text);
            byte[] output = doEncrypt(input);
            return options.byteCodec.encode(output);
        }

        /**
         * 解密, 使用密钥解密
         *
         * @param ciphertext 待解密的密文
         * @return 解密后的明文
         */
        @Override
        public String decrypt(String ciphertext) {
            if (options.secretKey == null) {
                throw new ServiceException(ResultCode.PARAMETER_IS_REQUIRED).setDetails("secretKey must not be null.");
            }
            VerifyTools.requireNonNull(ciphertext, "ciphertext");
            byte[] input = options.byteCodec.decode(ciphertext);
            byte[] output = doDecrypt(input);
            String text = options.textCodec.encode(output);
            int randomChars = options.randomChars;
            return randomChars <= 0 ? text : text.substring(randomChars, text.length() - randomChars);
        }

        /**
         * 加密, 使用密钥加密
         *
         * @param plaintext 待加密的明文
         * @return 加密后的密文
         */
        @Override
        public byte[] encrypt(byte[] plaintext) {
            if (options.secretKey == null) {
                throw new ServiceException(ResultCode.PARAMETER_IS_REQUIRED).setDetails("secretKey must not be null.");
            }
            VerifyTools.requireNonNull(plaintext, "plaintext");
            return doEncrypt(plaintext);
        }

        /**
         * 解密, 使用密钥解密
         *
         * @param ciphertext 待解密的密文
         * @return 解密后的明文
         */
        @Override
        public byte[] decrypt(byte[] ciphertext) {
            if (options.secretKey == null) {
                throw new ServiceException(ResultCode.PARAMETER_IS_REQUIRED).setDetails("secretKey must not be null.");
            }
            VerifyTools.requireNonNull(ciphertext, "ciphertext");
            return doDecrypt(ciphertext);
        }
    }
}
