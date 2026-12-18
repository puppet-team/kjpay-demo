<?php

declare(strict_types=1);

namespace Kjpay\Demo\Tests;

use Kjpay\Demo\Crypto\RsaSigner;
use Kjpay\Demo\OpenApi\OpenApiPaths;
use PHPUnit\Framework\TestCase;

final class RsaSignerTest extends TestCase
{
    public function testCanonicalSortsAsciiAndSkipsBlankFields(): void
    {
        $fields = [
            'timestamp' => 1735286400000,
            'merchantNo' => 'M20240001',
            'nonce' => 'abc',
            'keyVersion' => '',
            'sign' => 'should-be-ignored',
        ];
        $this->assertSame(
            'merchantNo=M20240001&nonce=abc&timestamp=1735286400000',
            RsaSigner::canonical($fields)
        );
    }

    public function testUploadSignCanonicalOrder(): void
    {
        $fields = [
            'timestamp' => '1',
            'path' => OpenApiPaths::FILES_UPLOAD,
            'merchantNo' => 'M1',
            'nonce' => 'n',
        ];
        $this->assertSame(
            'merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1',
            RsaSigner::canonical($fields)
        );
    }
}