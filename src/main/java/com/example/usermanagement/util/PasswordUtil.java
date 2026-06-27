package com.example.usermanagement.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public class PasswordUtil {
    private static final String ALGORITHM = "MD5";

    public static String generateSalt() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    public static String encryptPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            String input = password + salt;
            byte[] digest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    public static boolean verifyPassword(String rawPassword, String encryptedPassword, String salt) {
        String encrypted = encryptPassword(rawPassword, salt);
        return encrypted.equals(encryptedPassword);
    }
}