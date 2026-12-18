<?php

declare(strict_types=1);

namespace Kjpay\Demo\Crypto;

use phpseclib3\Crypt\PublicKeyLoader;
use phpseclib3\Crypt\RSA;
use RuntimeException;

/**
 * RSA 数字信封：OAEP SHA-256 + MGF1-SHA-256，与网关 / Node oaepHash=sha256 一致。
 */
final class RsaEnvelope
{
    public static function wrapKey(string $contentKey, string $publicKeyPem): string
    {
        $key = PublicKeyLoader::load($publicKeyPem)
            ->withPadding(RSA::ENCRYPTION_OAEP)
            ->withHash('sha256')
            ->withMGFHash('sha256');

        $wrapped = $key->encrypt($contentKey);
        if ($wrapped === false) {
            throw new RuntimeException('RSA 封装会话密钥失败');
        }

        return $wrapped;
    }

    public static function unwrapKey(string $wrappedKey, string $privateKeyPem): string
    {
        $key = PublicKeyLoader::load($privateKeyPem)
            ->withPadding(RSA::ENCRYPTION_OAEP)
            ->withHash('sha256')
            ->withMGFHash('sha256');

        $plain = $key->decrypt($wrappedKey);
        if ($plain === false) {
            throw new RuntimeException('RSA 解封装会话密钥失败');
        }

        return $plain;
    }
}