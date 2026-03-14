package com.tcm.backend.common.util;

import com.tcm.backend.common.exception.BusinessException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordHashUtil {

    private PasswordHashUtil() {
    }

    public static String sha256(String rawPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((salt + rawPassword).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte item : bytes) {
                String hex = Integer.toHexString(item & 0xff);
                if (hex.length() < 2) {
                    builder.append('0');
                }
                builder.append(hex);
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new BusinessException(500, "密码摘要算法不可用");
        }
    }

    public static boolean matches(String rawPassword, String salt, String passwordHash) {
        return sha256(rawPassword, salt).equalsIgnoreCase(passwordHash);
    }
}
