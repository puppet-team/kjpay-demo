<?php

declare(strict_types=1);

namespace Kjpay\Demo\Crypto;

use RuntimeException;

/**
 * AES-256-GCM：打包格式为 IV(12) ‖ 密文 ‖ tag(16)，与网关 AesUtil 一致。
 */
final class AesGcm
{
    public const KEY_BYTES = 32;
    public const IV_LENGTH = 12;
    public const TAG_BYTES = 16;

    public static function newContentKey(): string
    {
        return random_bytes(self::KEY_BYTES);
    }

    public static function encrypt(string $contentKey, string $plain): string
    {
        $iv = random_bytes(self::IV_LENGTH);
        $tag = '';
        $cipher = openssl_encrypt(
            $plain,
            'aes-256-gcm',
            $contentKey,
            OPENSSL_RAW_DATA,
            $iv,
            $tag,
            '',
            self::TAG_BYTES
        );
        if ($cipher === false) {
            throw new RuntimeException('AES-GCM 加密失败');
        }

        return $iv . $cipher . $tag;
    }

    public static function decrypt(string $contentKey, string $packed): string
    {
        if (strlen($packed) <= self::IV_LENGTH + self::TAG_BYTES) {
            throw new RuntimeException('data 长度非法，至少需要 IV + 16 字节 tag');
        }
        $iv = substr($packed, 0, self::IV_LENGTH);
        $cipherWithTag = substr($packed, self::IV_LENGTH);
        $tag = substr($cipherWithTag, -self::TAG_BYTES);
        $cipher = substr($cipherWithTag, 0, -self::TAG_BYTES);

        $plain = openssl_decrypt(
            $cipher,
            'aes-256-gcm',
            $contentKey,
            OPENSSL_RAW_DATA,
            $iv,
            $tag
        );
        if ($plain === false) {
            throw new RuntimeException('AES-GCM 解密失败（tag 或密钥错误）');
        }

        return $plain;
    }
}