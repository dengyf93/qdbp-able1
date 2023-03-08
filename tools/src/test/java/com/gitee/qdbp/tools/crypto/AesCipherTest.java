package com.gitee.qdbp.tools.crypto;

import org.testng.annotations.Test;
import com.gitee.qdbp.tools.codec.bytes.Base58Codec;
import com.gitee.qdbp.tools.codec.bytes.Base64Codec;
import com.gitee.qdbp.tools.utils.RandomTools;

/**
 * AesCipherTest
 *
 * @author zhaohuihua
 * @version 20230308
 */
@Test
public class AesCipherTest {

    @Test
    public void test() {
        System.out.println("-- AES CBC ---------------------------");
        String ciphertext="nohc1YmDPtMGG3DtxkeoJiUb+OuCOq8UAahU8VZ5WrVGC2u7kxamfTjpeN1KeQ2NHuAvAozSoOWzwy+Yy4id0h2dnST+HGTiyWCwpo+ZSfhvKZHr+3vr5TvFayq4ve5uXEUKjW03OALMJTnB7b59V5SGNcGX9K420Ms7bVR+9zDkgT3GBAeCxUpS2vcvSdk1DYwaTD/wOKUN+zCNMsXGNqK4bLkxRzVbLL5nr/CZxvoLExbnTAKQq62aSxazLFRtfP5iB57soCA2ihCjQGSKDpZwGawO4HF78jptW7PzRl2oIDtN4z1vKfy/owVeFZERe60fWHHTCm56ZLbEiU/HShTP+hPrUc3ktZVXZXNZVdQ8Np9wify5l6sR/M4ew4LmGVr1GZldQ0ohK1LAc/2oZbfG0P/YVCI8oaW38RCJMfWpqHKw8nNnjqUsbn1QLLOm6DpA8Gwq/3GG23lSqazG0g==";
        String secretKey="DZO3/fF/kztY43IIhHOwxw==";
        String initVector="dd8GXfeZMzOr1U9CL+R80w==";
        System.out.println("ciphertext = " + ciphertext);
        System.out.println("secretKey  = " + secretKey);
        System.out.println("initVector = " + initVector);
        String plaintext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(secretKey, Base64Codec.INSTANCE)
                    .byteCodec(Base64Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector, Base64Codec.INSTANCE);
            // 解密测试
            plaintext = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + plaintext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(secretKey, Base64Codec.INSTANCE)
                    .byteCodec(Base64Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector, Base64Codec.INSTANCE);
            // 加密测试
            String output = aesCipher.encrypt(plaintext);
            System.out.println("加密: " + output);
        }
    }

    @Test
    public void testEcbCipher1() {
        System.out.println("-- AES ECB 1 ---------------------------");
        String string = "[AES 加密解密 测试]";
        // 生成随机AES密码
        String aesKey = RandomTools.generateString(20);
        System.out.println("密钥: " + aesKey);
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildEcbCipher();
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildEcbCipher();
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }

    @Test
    public void testEcbCipher2() {
        System.out.println("-- AES ECB 2 ---------------------------");
        String string = "[AES 加密解密 测试]";
        byte[] keyBytes = new byte[32];
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(keyBytes)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildEcbCipher();
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(keyBytes)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildEcbCipher();
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }


    @Test
    public void testCbcCipher1() {
        System.out.println("-- AES CBC 1 ---------------------------");
        String string = "[AES 加密解密 测试]";
        // 生成随机AES密码
        String aesKey = RandomTools.generateString(20);
        System.out.println("密钥: " + aesKey);
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher();
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher();
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }

    @Test
    public void testCbcCipher2() {
        System.out.println("-- AES CBC 2 ---------------------------");
        String string = "[AES 加密解密 测试]";
        byte[] keyBytes = new byte[32];
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(keyBytes)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher();
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(keyBytes)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher();
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }

    @Test
    public void testCbcCipher3() {
        System.out.println("-- AES CBC 3 ---------------------------");
        String string = "[AES 加密解密 测试]";
        // 生成随机AES密码
        String aesKey = RandomTools.generateString(20);
        String initVector = RandomTools.generateString(16);
        System.out.println("密钥: " + aesKey);
        System.out.println("向量: " + initVector);
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector);
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector);
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }

    @Test
    public void testCbcCipher4() {
        System.out.println("-- AES CBC 4 ---------------------------");
        String string = "[AES 加密解密 测试]";
        // 生成随机AES密码
        byte[] aesKey = AesCipher.generateSecretKey();
        byte[] initVector = AesCipher.generateCbcInitVector();
        System.out.println("密钥: " + Base58Codec.INSTANCE.encode(aesKey));
        System.out.println("向量: " + Base58Codec.INSTANCE.encode(initVector));
        String ciphertext;
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector);
            // 加密测试
            ciphertext = aesCipher.encrypt(string);
            System.out.println("加密: " + ciphertext);
        }
        {
            // AES实例
            CipherService aesCipher = AesCipher.builder()
                    .secretKey(aesKey)
                    .byteCodec(Base58Codec.INSTANCE)
                    .buildCbcCipher()
                    .initVector(initVector);
            // 解密测试
            String output = aesCipher.decrypt(ciphertext);
            System.out.println("解密: " + output);
        }
    }
}
