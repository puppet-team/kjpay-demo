<?php

declare(strict_types=1);

namespace Kjpay\Demo\Notify;

/** 出款终态通知验签：HMAC-SHA256(timestamp + "\n" + body)。 */
final class NotifyHmacVerifier
{
    public const HEADER_TIMESTAMP = 'X-Kjpay-Notify-Timestamp';
    public const HEADER_SIGN = 'X-Kjpay-Notify-Sign';
    public const HEADER_MERCHANT_NO = 'X-Kjpay-Merchant-No';
    public const HEADER_BIZ_TYPE = 'X-Kjpay-Notify-Biz-Type';
    public const HEADER_BIZ_KEY = 'X-Kjpay-Notify-Biz-Key';

    public static function verify(string $notifySecret, string $timestamp, string $body, string $signHex): bool
    {
        if ($notifySecret === '' || $timestamp === '' || $body === '' || $signHex === '') {
            return false;
        }
        $expected = self::hmacSha256Hex($notifySecret, $timestamp . "\n" . $body);

        return hash_equals($expected, strtolower(trim($signHex)));
    }

    public static function hmacSha256Hex(string $secret, string $content): string
    {
        return hash_hmac('sha256', $content, $secret);
    }

    private function __construct()
    {
    }
}
