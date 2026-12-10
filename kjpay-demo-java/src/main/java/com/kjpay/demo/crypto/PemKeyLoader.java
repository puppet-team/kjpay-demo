package com.kjpay.demo.crypto;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * PEM 证书/密钥读取（加密模块·密钥装载层）。
 * 位置既可以是配置目录下的 classpath 资源（如 cert/platform-rsa-public.pem），也可以是绝对文件路径。
 */
public final class PemKeyLoader {

    private static final String PUBLIC_HEADER = "-----BEGIN PUBLIC KEY-----";
    private static final String PUBLIC_FOOTER = "-----END PUBLIC KEY-----";
    private static final String PRIVATE_HEADER = "-----BEGIN PRIVATE KEY-----";
    private static final String PRIVATE_FOOTER = "-----END PRIVATE KEY-----";

    public static PublicKey readPublicKey(String location) throws IOException, GeneralSecurityException {
        byte[] der = pemBytes(readText(location), location, PUBLIC_HEADER, PUBLIC_FOOTER);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    }

    public static PrivateKey readPrivateKey(String location) throws IOException, GeneralSecurityException {
        byte[] der = pemBytes(readText(location), location, PRIVATE_HEADER, PRIVATE_FOOTER);
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    /** 先按 classpath 资源找（resources 根目录，如 cert/xxx.pem），找不到再当文件系统路径。 */
    private static String readText(String location) throws IOException {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(location)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        Path file = Path.of(location);
        if (!Files.exists(file)) {
            throw new IOException("未找到密钥文件（classpath 与文件系统均无）: " + location);
        }
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    private static byte[] pemBytes(String text, String location, String header, String footer) throws IOException {
        int begin = text.indexOf(header);
        int end = text.indexOf(footer);
        if (begin < 0 || end < 0) {
            throw new IOException("PEM 格式不符，缺少 " + header + " 标记: " + location);
        }
        String body = text.substring(begin + header.length(), end).replaceAll("\\s", "");
        return Base64.getDecoder().decode(body);
    }

    private PemKeyLoader() {
    }
}
