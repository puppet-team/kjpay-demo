<?php

declare(strict_types=1);

namespace Kjpay\Demo\Crypto;

use RuntimeException;

/**
 * RSA2（SHA256withRSA）签名与 canonical 串，与网关 SignUtil 对齐。
 */
final class RsaSigner
{
    public const SIGN_TYPE = 'RSA2';

    /**
     * @param array<string, mixed> $fields
     */
    public static function canonical(array $fields): string
    {
        $filtered = [];
        foreach ($fields as $key => $value) {
            if ($key === 'sign' || $value === null) {
                continue;
            }
            $s = is_string($value) ? $value : (string) $value;
            if ($s === '') {
                continue;
            }
            $filtered[(string) $key] = $s;
        }
        ksort($filtered, SORT_STRING);
        $parts = [];
        foreach ($filtered as $k => $v) {
            $parts[] = $k . '=' . $v;
        }

        return implode('&', $parts);
    }

    public static function sign(string $privateKeyPem, string $content): string
    {
        $key = openssl_pkey_get_private($privateKeyPem);
        if ($key === false) {
            throw new RuntimeException('商户私钥无效');
        }
        $signature = '';
        if (!openssl_sign($content, $signature, $key, OPENSSL_ALGO_SHA256)) {
            throw new RuntimeException('RSA 签名失败');
        }

        return base64_encode($signature);
    }

    public static function verify(string $publicKeyPem, string $content, string $signBase64): bool
    {
        $key = openssl_pkey_get_public($publicKeyPem);
        if ($key === false) {
            return false;
        }
        $sig = base64_decode($signBase64, true);
        if ($sig === false) {
            return false;
        }
        $result = openssl_verify($content, $sig, $key, OPENSSL_ALGO_SHA256);

        return $result === 1;
    }
}