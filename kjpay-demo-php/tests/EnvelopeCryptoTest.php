<?php

declare(strict_types=1);

namespace Kjpay\Demo\Tests;

use Kjpay\Demo\Crypto\AesGcm;
use Kjpay\Demo\Crypto\EnvelopeCrypto;
use Kjpay\Demo\Crypto\RsaEnvelope;
use Kjpay\Demo\Crypto\RsaSigner;
use PHPUnit\Framework\TestCase;
use phpseclib3\Crypt\RSA;

final class EnvelopeCryptoTest extends TestCase
{
    private static string $platformPrivatePem;
    private static string $platformPublicPem;
    private static string $merchantPrivatePem;
    private static string $merchantPublicPem;
    private static EnvelopeCrypto $crypto;

    public static function setUpBeforeClass(): void
    {
        [$platformPrivate, $platformPublic] = self::generateKeyPair();
        [$merchantPrivate, $merchantPublic] = self::generateKeyPair();
        self::$platformPrivatePem = $platformPrivate;
        self::$platformPublicPem = $platformPublic;
        self::$merchantPrivatePem = $merchantPrivate;
        self::$merchantPublicPem = $merchantPublic;
        self::$crypto = new EnvelopeCrypto(
            self::$platformPublicPem,
            self::$merchantPrivatePem,
            'M20240001',
            '1'
        );
    }

    public function testRequestEnvelopeVerifiesAndDecryptsOnGatewaySide(): void
    {
        $plain = '{"merchantOrderNo":"M20261210001","amount":20000,"mode":"CHECKOUT"}';
        $envelope = self::$crypto->seal($plain);

        $this->assertSame('M20240001', $envelope['merchantNo']);
        $this->assertSame('AES', $envelope['encryptType']);
        $this->assertSame('RSA2', $envelope['signType']);
        $this->assertSame(32, strlen((string) $envelope['nonce']));

        $this->assertTrue(RsaSigner::verify(
            self::$merchantPublicPem,
            RsaSigner::canonical($envelope),
            (string) $envelope['sign']
        ));

        $contentKey = RsaEnvelope::unwrapKey(
            base64_decode((string) $envelope['key'], true) ?: '',
            self::$platformPrivatePem
        );
        $plainBytes = AesGcm::decrypt(
            $contentKey,
            base64_decode((string) $envelope['data'], true) ?: ''
        );
        $this->assertSame($plain, $plainBytes);
    }

    public function testResponseEnvelopeOpensOnMerchantSide(): void
    {
        $bizJson = '{"code":200,"message":"success","data":{"status":"PROCESSING"}}';
        $contentKey = AesGcm::newContentKey();
        $resp = [
            'code' => '0000',
            'merchantNo' => 'M20240001',
            'version' => EnvelopeCrypto::PROTOCOL_VERSION,
            'encryptType' => EnvelopeCrypto::ENCRYPT_TYPE,
            'signType' => RsaSigner::SIGN_TYPE,
            'keyVersion' => '1',
            'timestamp' => 1735286400000,
            'nonce' => '0123456789abcdef0123456789abcdef',
            'data' => base64_encode(AesGcm::encrypt($contentKey, $bizJson)),
            'key' => base64_encode(RsaEnvelope::wrapKey($contentKey, self::$merchantPublicPem)),
        ];
        $resp['sign'] = RsaSigner::sign(self::$platformPrivatePem, RsaSigner::canonical($resp));

        $opened = self::$crypto->openResponse(json_encode($resp, JSON_THROW_ON_ERROR));
        $this->assertStringContainsString('PROCESSING', $opened);
        $this->assertSame(
            json_decode($bizJson, true),
            json_decode($opened, true)
        );
    }

    public function testPlainGatewayErrorBodyPassesThrough(): void
    {
        $body = '{"code":"4001","message":"商户号不存在"}';
        $this->assertSame($body, self::$crypto->openResponse($body));
    }

    /** @return array{0: string, 1: string} */
    private static function generateKeyPair(): array
    {
        $private = RSA::createKey(2048);

        return [$private->toString('PKCS8'), $private->getPublicKey()->toString('PKCS8')];
    }
}