<?php

declare(strict_types=1);

namespace Kjpay\Demo\Tests;

use Kjpay\Demo\Notify\NotifyHmacVerifier;
use PHPUnit\Framework\TestCase;

final class NotifyHmacVerifierTest extends TestCase
{
    public function testNotifyHmacRoundTrip(): void
    {
        $secret = 'test-notify-secret';
        $ts = '1735286400000';
        $body = '{"orderNo":"P1","status":"COMPLETED"}';
        $sign = NotifyHmacVerifier::hmacSha256Hex($secret, $ts . "\n" . $body);
        $this->assertTrue(NotifyHmacVerifier::verify($secret, $ts, $body, $sign));
    }
}