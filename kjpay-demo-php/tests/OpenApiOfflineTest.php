<?php

declare(strict_types=1);

namespace Kjpay\Demo\Tests;

use Kjpay\Demo\Crypto\EnvelopeCrypto;
use Kjpay\Demo\Crypto\RsaSigner;
use Kjpay\Demo\Notify\NotifyHmacVerifier;
use Kjpay\Demo\OpenApi\Paths;
use Kjpay\Demo\Param\JsonParam;
use PHPUnit\Framework\TestCase;

final class OpenApiOfflineTest extends TestCase
{
    public function testOpenApiPathsAreUnderRsaPrefix(): void
    {
        self::assertStringStartsWith('/api/rsa/openapi/v1/', Paths::PAYOUTS_CREATE);
        self::assertSame('/api/rsa/openapi/v1/files/upload', Paths::FILES_UPLOAD);
    }

    public function testEmptyAccountRequestIsAnObject(): void
    {
        self::assertSame('{}', JsonParam::empty()->plainJson());
    }

    public function testJsonParamDropsEmpty(): void
    {
        $json = JsonParam::of([
            'amount' => '100.00',
            'sellCurrency' => '',
            'note' => null,
        ])->plainJson();
        self::assertStringContainsString('amount', $json);
        self::assertStringNotContainsString('sellCurrency', $json);
        self::assertStringNotContainsString('note', $json);
    }

    public function testUploadSignCanonicalOrder(): void
    {
        $fields = [
            'timestamp' => '1',
            'path' => Paths::FILES_UPLOAD,
            'merchantNo' => 'M1',
            'nonce' => 'n',
        ];
        self::assertSame(
            'merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1',
            RsaSigner::canonical($fields)
        );
    }

    public function testNotifyHmacRoundTrip(): void
    {
        $secret = 'test-notify-secret';
        $ts = '1735286400000';
        $body = '{"orderNo":"P1","status":"COMPLETED"}';
        $sign = NotifyHmacVerifier::hmacSha256Hex($secret, $ts . "\n" . $body);
        self::assertTrue(NotifyHmacVerifier::verify($secret, $ts, $body, $sign));
    }

    public function testProtocolConstants(): void
    {
        self::assertSame('1.0', EnvelopeCrypto::PROTOCOL_VERSION);
        self::assertSame('AES', EnvelopeCrypto::ENCRYPT_TYPE);
        self::assertSame('RSA2', RsaSigner::SIGN_TYPE);
    }
}
