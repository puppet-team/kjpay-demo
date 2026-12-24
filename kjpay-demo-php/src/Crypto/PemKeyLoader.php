<?php

declare(strict_types=1);

namespace Kjpay\Demo\Crypto;

use RuntimeException;

/**
 * PEM 公钥 / PKCS#8 私钥读取。
 */
final class PemKeyLoader
{
    public static function readPublicKeyPem(string $location): string
    {
        return self::normalizePem(self::readText($location), 'PUBLIC KEY');
    }

    public static function readPrivateKeyPem(string $location): string
    {
        return self::normalizePem(self::readText($location), 'PRIVATE KEY');
    }

    private static function readText(string $location): string
    {
        if (is_file($location)) {
            $text = file_get_contents($location);
            if ($text === false) {
                throw new RuntimeException('读取密钥文件失败: ' . $location);
            }

            return $text;
        }
        throw new RuntimeException('未找到密钥文件: ' . $location);
    }

    private static function normalizePem(string $text, string $label): string
    {
        $header = '-----BEGIN ' . $label . '-----';
        $footer = '-----END ' . $label . '-----';
        if (!str_contains($text, $header)) {
            throw new RuntimeException('PEM 格式不符，缺少 ' . $header);
        }

        return $text;
    }
}