<?php

declare(strict_types=1);

namespace Kjpay\Demo\Crypto;

use RuntimeException;

/**
 * 商户侧 JSON 信封组包 / 响应拆包。
 */
final class EnvelopeCrypto
{
    public const PROTOCOL_VERSION = '1.0';
    public const ENCRYPT_TYPE = 'AES';

    private const NONCE_BYTES = 16;

    public function __construct(
        private readonly string $platformPublicKeyPem,
        private readonly string $merchantPrivateKeyPem,
        private readonly string $merchantNo,
        private readonly string $keyVersion,
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function seal(string $plainJson): array
    {
        $contentKey = AesGcm::newContentKey();
        $data = AesGcm::encrypt($contentKey, $plainJson);
        $wrappedKey = RsaEnvelope::wrapKey($contentKey, $this->platformPublicKeyPem);

        $envelope = [
            'merchantNo' => $this->merchantNo,
            'version' => self::PROTOCOL_VERSION,
            'encryptType' => self::ENCRYPT_TYPE,
            'signType' => RsaSigner::SIGN_TYPE,
            'keyVersion' => $this->keyVersion,
            'timestamp' => (int) (microtime(true) * 1000),
            'nonce' => bin2hex(random_bytes(self::NONCE_BYTES)),
            'data' => base64_encode($data),
            'key' => base64_encode($wrappedKey),
        ];
        $envelope['sign'] = RsaSigner::sign(
            $this->merchantPrivateKeyPem,
            RsaSigner::canonical($envelope)
        );

        return $envelope;
    }

 	public function openResponse(string $responseBody): string
    {
        /** @var array<string, mixed>|null $resp */
        $resp = json_decode($responseBody, true);
        if (!is_array($resp)) {
            return $responseBody;
        }
        $data = $resp['data'] ?? null;
        $key = $resp['key'] ?? null;
        $sign = $resp['sign'] ?? null;
        if (!is_string($data) || !is_string($key) || !is_string($sign)) {
            return $responseBody;
        }
        if (!RsaSigner::verify(
            $this->platformPublicKeyPem,
            RsaSigner::canonical($resp),
            $sign
        )) {
            throw new RuntimeException('响应验签失败');
        }

        $contentKey = RsaEnvelope::unwrapKey(
            base64_decode($key, true) ?: '',
            $this->merchantPrivateKeyPem
        );
        $plain = AesGcm::decrypt($contentKey, base64_decode($data, true) ?: '');

        return self::prettyJson($plain);
    }

    public function merchantNo(): string
    {
        return $this->merchantNo;
    }

    public static function toJson(mixed $value): string
    {
        return json_encode($value, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES)
            ?: throw new RuntimeException('JSON 编码失败');
    }

    public static function compactPlainJson(array $fields): string
    {
        $compact = [];
        foreach ($fields as $name => $value) {
            if ($value === null) {
                continue;
            }
            if (is_string($value) && $value === '') {
                continue;
            }
            $compact[$name] = $value;
        }

        return self::toJson((object) $compact);
    }

    private static function prettyJson(string $json): string
    {
        $decoded = json_decode($json, true);
        if ($decoded === null && json_last_error() !== JSON_ERROR_NONE) {
            return $json;
        }

        return json_encode($decoded, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PRETTY_PRINT)
            ?: $json;
    }
}