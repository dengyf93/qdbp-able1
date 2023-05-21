package com.gitee.qdbp.tools.crypto;

import java.security.AlgorithmParameters;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidParameterSpecException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * AES加密工具类
 *
 * @author zhaohuihua
 * @version 20200510
 */
public class AesTools {

    private final static String ALGORITHM = "AES";
    private final static String SHA1PRNG = "SHA1PRNG";

    private final static String ECB_CIPHER = "AES/ECB/PKCS5Padding";
    private final static String CBC_CIPHER = "AES/CBC/PKCS5Padding";

    /**
     * ECB数据加密
     *
     * @param data 待加密的数据
     * @param key 密钥
     * @return 加密后的数据
     */
    public static byte[] ecbEncrypt(byte[] data, SecretKey key) {
        Cipher cipher = getEcbCipherInstance(ECB_CIPHER, key, Cipher.ENCRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * ECB数据加密
     *
     * @param data 待加密的数据
     * @param padding 填充方式
     * @param key 密钥
     * @return 加密后的数据
     */
    public static byte[] ecbEncrypt(byte[] data, String padding, SecretKey key) {
        String algorithm = padding == null ? ECB_CIPHER : "AES/ECB/" + padding;
        Cipher cipher = getEcbCipherInstance(algorithm, key, Cipher.ENCRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * ECB数据解密
     *
     * @param data 待解密的数据
     * @param key 密钥
     * @return 解密后的数据
     */
    public static byte[] ecbDecrypt(byte[] data, SecretKey key) {
        Cipher cipher = getEcbCipherInstance(ECB_CIPHER, key, Cipher.DECRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * ECB数据解密
     *
     * @param data 待解密的数据
     * @param padding 填充方式
     * @param key 密钥
     * @return 解密后的数据
     */
    public static byte[] ecbDecrypt(byte[] data, String padding, SecretKey key) {
        String algorithm = padding == null ? ECB_CIPHER : "AES/ECB/" + padding;
        Cipher cipher = getEcbCipherInstance(algorithm, key, Cipher.DECRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * CBC数据加密
     *
     * @param data 待加密的数据
     * @param iv 初始向量
     * @param key 密钥
     * @return 加密后的数据
     */
    public static byte[] cbcEncrypt(byte[] data, byte[] iv, SecretKey key) {
        Cipher cipher = getCbcCipherInstance(CBC_CIPHER, key, iv, Cipher.ENCRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * CBC数据加密
     *
     * @param data 待加密的数据
     * @param iv 初始向量
     * @param padding 填充方式
     * @param key 密钥
     * @return 加密后的数据
     */
    public static byte[] cbcEncrypt(byte[] data, byte[] iv, String padding, SecretKey key) {
        String algorithm = padding == null ? CBC_CIPHER : "AES/CBC/" + padding;
        Cipher cipher = getCbcCipherInstance(algorithm, key, iv, Cipher.ENCRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * CBC数据解密
     *
     * @param data 待解密的数据
     * @param iv 初始向量
     * @param key 密钥
     * @return 解密后的数据
     */
    public static byte[] cbcDecrypt(byte[] data, byte[] iv, SecretKey key) {
        Cipher cipher = getCbcCipherInstance(CBC_CIPHER, key, iv, Cipher.DECRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    /**
     * CBC数据解密
     *
     * @param data 待解密的数据
     * @param iv 初始向量
     * @param key 密钥
     * @param padding 填充方式
     * @return 解密后的数据
     */
    public static byte[] cbcDecrypt(byte[] data, byte[] iv, String padding, SecretKey key) {
        String algorithm = padding == null ? CBC_CIPHER : "AES/CBC/" + padding;
        Cipher cipher = getCbcCipherInstance(algorithm, key, iv, Cipher.DECRYPT_MODE);
        return cipherDoFinal(data, cipher);
    }

    private static byte[] cipherDoFinal(byte[] data, Cipher cipher) {
        try {
            return cipher.doFinal(data);
        } catch (BadPaddingException e) {
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR, e);
        } catch (IllegalBlockSizeException e) {
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR, e);
        }
    }

    private static Cipher getEcbCipherInstance(String algorithm, Key secretKey, int cipherMode) {
        try {
            Cipher cipher = Cipher.getInstance(algorithm);
            cipher.init(cipherMode, secretKey);
            return cipher;
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (NoSuchPaddingException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (InvalidKeyException e) {
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR, e);
        }
    }

    private static Cipher getCbcCipherInstance(String algorithm, Key secretKey, byte[] ivBytes, int cipherMode) {
        try {
            Cipher cipher = Cipher.getInstance(algorithm);
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("AES");
            parameters.init(new IvParameterSpec(ivBytes));
            cipher.init(cipherMode, secretKey, parameters);
            return cipher;
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (NoSuchPaddingException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (InvalidKeyException e) {
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR, e);
        } catch (InvalidAlgorithmParameterException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        } catch (InvalidParameterSpecException e) {
            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR, e);
        }
    }

    /**
     * 根据密钥数据生成密钥对象
     *
     * @param keyBytes 密钥数据
     * @param keyPadding key是否需要补全(如果key是32位的16进制字符串则不需要)
     * @return SecretKey对象
     */
    public static SecretKey generateSecretKey(byte[] keyBytes, boolean keyPadding) {
        try {
            if (!keyPadding) {
                return new SecretKeySpec(keyBytes, ALGORITHM);
            } else {
                KeyGenerator kgen = KeyGenerator.getInstance(ALGORITHM);
                // 不能用这个, 在linux下每次生成密钥是随机的
                // kgen.init(128, new SecureRandom(pwd.getBytes()));
                SecureRandom secureRandom = SecureRandom.getInstance(SHA1PRNG);
                secureRandom.setSeed(keyBytes);
                kgen.init(128, secureRandom);
                SecretKey secretKey = kgen.generateKey();
                return new SecretKeySpec(secretKey.getEncoded(), ALGORITHM);
            }
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        }
    }

    /** 生成安全密钥 **/
    public static byte[] generateSecretKey() {
        try {
            SecureRandom sr = SecureRandom.getInstanceStrong();
            return sr.generateSeed(32);
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        }
    }

    /** 生成随机CBC初始向量 **/
    public static byte[] generateCbcInitVector() {
        try {
            SecureRandom sr = SecureRandom.getInstanceStrong();
            return sr.generateSeed(16);
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException(ResultCode.SERVER_INNER_ERROR, e);
        }
    }

}
