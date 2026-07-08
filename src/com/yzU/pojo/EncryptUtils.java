package com.yzU.pojo;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/**
 * 加密工具类 - 密码MD5+盐值加密
 */
public class EncryptUtils {
    // 生成随机盐值（16位）
    public static String generateSalt() {
        Random random = new Random();
        StringBuilder salt = new StringBuilder(16);
        salt.append(random.nextInt(99999999)).append(random.nextInt(99999999));
        return salt.toString().substring(0, 16);
    }

    // MD5加密（密码+盐值）
    public static String md5Encrypt(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = (password + salt).getBytes();
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
}