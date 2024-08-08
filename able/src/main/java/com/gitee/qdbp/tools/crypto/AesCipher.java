package com.gitee.qdbp.tools.crypto;

import javax.crypto.SecretKey;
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

    public static class Options {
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

        /** 输入输出文本的编解码方式 **/
        public TextCodec getTextCodec() {
            return textCodec;
        }

        /** 输入输出Byte的编解码方式 **/
        public ByteCodec getByteCodec() {
            return byteCodec;
        }

        /** 密钥Bytes **/
        public byte[] getSecretBytes() {
            return secretKey.getEncoded();
        }

        /** 密钥字符串 **/
        public String getSecretKey() {
            return byteCodec.encode(secretKey.getEncoded());
        }

        /** 密钥字符串 **/
        public String getSecretKey(ByteCodec byteCodec) {
            return byteCodec.encode(secretKey.getEncoded());
        }

        /** 填充方式, 默认为 PKCS5Padding **/
        public String getPadding() {
            return padding;
        }

        /** 增加几位随机字符参与加密 **/
        public int getRandomChars() {
            return randomChars;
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

        /** 生成密钥 **/
        public Builder generateKey() {
            byte[] secretKey = generateSecretKey();
            this.o.secretKey = AesTools.generateSecretKey(secretKey, false);
            return this;
        }

        /** 密钥字符串 **/
        public Builder secretKey(String stringKey) {
            VerifyTools.requireNotBlank(stringKey, "stringKey");
            return secretKey(stringKey, TextCodec.UTF8, true);
        }

        /** 密钥字符串 **/
        public Builder secretKey(String stringKey, ByteCodec keyCodec) {
            VerifyTools.requireNotBlank(stringKey, "stringKey");
            VerifyTools.requireNonNull(keyCodec, "keyCodec");
            // TextCodec相当于string.getBytes(), 即表明密钥是字符串, 长度一般不符合要求
            // HexCodec/Base64Codec/Base58Codec, 一般说明密钥是byte[]
            boolean keyPadding = keyCodec instanceof TextCodec;
            return secretKey(stringKey, keyCodec, keyPadding);
        }

        /** 密钥字符串 **/
        public Builder secretKey(String stringKey, ByteCodec keyCodec, boolean keyPadding) {
            VerifyTools.requireNotBlank(stringKey, "stringKey");
            VerifyTools.requireNonNull(keyCodec, "keyCodec");
            this.o.secretKey = AesTools.generateSecretKey(keyCodec.decode(stringKey), keyPadding);
            return this;
        }

        /** 密钥Bytes, 长度必须为16/24/32 **/
        public Builder secretKey(byte[] secretKey) {
            VerifyTools.requireNonNull(secretKey, "secretKey");
            return secretKey(secretKey, false);
        }

        /** 密钥Bytes, 长度不限 **/
        public Builder secretKey(byte[] secretKey, boolean keyPadding) {
            VerifyTools.requireNonNull(secretKey, "secretKey");
            this.o.secretKey = AesTools.generateSecretKey(secretKey, keyPadding);
            return this;
        }

        /** 密钥对象 **/
        public Builder secretKey(SecretKey secretKey) {
            VerifyTools.requireNonNull(secretKey, "secretKey");
            this.o.secretKey = secretKey;
            return this;
        }

        /** 填充方式, 默认为 PKCS5Padding **/
        public Builder padding(String padding) {
            VerifyTools.requireNotBlank(padding, "padding");
            this.o.padding = padding;
            return this;
        }

        /** 增加几位随机字符参与加密 **/
        public Builder randomChars(int randomChars) {
            this.o.randomChars = randomChars;
            return this;
        }

        public EcbCipher buildEcbCipher() {
            if (o.secretKey == null) {
                throw new IllegalStateException("SecretKey not configured");
            }
            return new EcbCipher(o);
        }

        public CbcDefault buildCbcCipher() {
            if (o.secretKey == null) {
                throw new IllegalStateException("SecretKey not configured");
            }
            return new CbcDefault(o);
        }
    }

    /** 默认CbcCipher, 固定使用0作为初始向量 **/
    public static class CbcDefault extends BaseCipher {

        private CbcDefault(Options options) {
            super(options);
        }

        /** 使用16个0作为初始向量 **/
        public CbcCipher zeroInitVector() {
            return new CbcCipher(o, new byte[16]);
        }

        /** 生成随机初始向量 **/
        public CbcCipher generateInitVector() {
            byte[] initVector = generateCbcInitVector();
            return new CbcCipher(o, initVector);
        }

        /** 使用指定的初始向量 (长度必须为16位) **/
        public CbcCipher initVector(byte[] initVector) {
            return new CbcCipher(o, initVector);
        }

        /** 使用字符串初始向量 (长度必须为16位) **/
        public CbcCipher initVector(String stringKey) {
            byte[] initVector = TextCodec.UTF8.decode(stringKey);
            return new CbcCipher(o, initVector);
        }

        /** 使用字符串初始向量 (解析为byte[]后长度必须为16位) **/
        public CbcCipher initVector(String stringKey, ByteCodec keyCodec) {
            byte[] initVector = keyCodec.decode(stringKey);
            return new CbcCipher(o, initVector);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            byte[] initVector = new byte[16];
            return AesTools.cbcEncrypt(plaintext, initVector, o.padding, o.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            byte[] initVector = new byte[16];
            return AesTools.cbcDecrypt(ciphertext, initVector, o.padding, o.secretKey);
        }
    }

    /** AES/CBC加密解密类 **/
    public static class CbcCipher extends BaseCipher {

        private final byte[] initVector;

        private CbcCipher(Options options, byte[] initVector) {
            super(options);
            this.initVector = initVector;
        }

        public byte[] getInitVectorBytes() {
            return initVector;
        }

        public String getInitVectorString() {
            return o.byteCodec.encode(initVector);
        }

        public String getInitVectorString(ByteCodec byteCodec) {
            return byteCodec.encode(initVector);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            return AesTools.cbcEncrypt(plaintext, initVector, o.padding, o.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            return AesTools.cbcDecrypt(ciphertext, initVector, o.padding, o.secretKey);
        }
    }

    /** AES/ECB加密解密类 **/
    public static class EcbCipher extends BaseCipher {

        private EcbCipher(Options options) {
            super(options);
        }

        @Override
        protected byte[] doEncrypt(byte[] plaintext) {
            return AesTools.ecbEncrypt(plaintext, o.padding, o.secretKey);
        }

        @Override
        protected byte[] doDecrypt(byte[] ciphertext) {
            return AesTools.ecbDecrypt(ciphertext, o.padding, o.secretKey);
        }
    }

    private static abstract class BaseCipher implements CipherService {

        protected final Options o;

        private BaseCipher(Options options) {
            this.o = options;
        }

        protected abstract byte[] doEncrypt(byte[] plaintext);

        protected abstract byte[] doDecrypt(byte[] ciphertext);

        public Options options() {
            return o;
        }

        /**
         * 加密, 使用密钥加密
         *
         * @param plaintext 待加密的明文
         * @return 加密后的密文
         */
        @Override
        public String encrypt(String plaintext) {
            VerifyTools.requireNonNull(plaintext, "plaintext");
            String text = plaintext;
            int randomChars = o.randomChars;
            if (randomChars > 0) {
                text = RandomTools.generateString(randomChars) + plaintext + RandomTools.generateString(randomChars);
            }
            byte[] input = o.textCodec.decode(text);
            byte[] output = doEncrypt(input);
            return o.byteCodec.encode(output);
        }

        /**
         * 解密, 使用密钥解密
         *
         * @param ciphertext 待解密的密文
         * @return 解密后的明文
         */
        @Override
        public String decrypt(String ciphertext) {
            VerifyTools.requireNonNull(ciphertext, "ciphertext");
            byte[] input = o.byteCodec.decode(ciphertext);
            byte[] output = doDecrypt(input);
            String text = o.textCodec.encode(output);
            int randomChars = o.randomChars;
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
            VerifyTools.requireNonNull(ciphertext, "ciphertext");
            return doDecrypt(ciphertext);
        }
    }
}
