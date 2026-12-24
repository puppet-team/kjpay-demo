<?php

declare(strict_types=1);

namespace Kjpay\Demo\Config;

use Kjpay\Demo\Crypto\EnvelopeCrypto;
use Kjpay\Demo\Crypto\PemKeyLoader;
use RuntimeException;

/**
 * 联调配置：环境变量 > ini/properties > 内置默认。
 */
final class DemoConfig
{
    public const DEFAULT_CONFIG_FILE = 'kjpay-demo.properties';

    /** @param array<string, string> $values */
    private function __construct(private readonly array $values)
    {
    }

    public static function load(?string $location = null): self
    {
        $location ??= getenv('KJPAY_DEMO_CONFIG') ?: self::DEFAULT_CONFIG_FILE;
        $props = [];
        $text = self::readConfigText((string) $location);
        foreach (preg_split('/\R/', $text) ?: [] as $line) {
            $line = trim($line);
            if ($line === '' || str_starts_with($line, '#') || str_starts_with($line, ';')) {
                continue;
            }
            $eq = strpos($line, '=');
            if ($eq === false) {
                continue;
            }
            $props[trim(substr($line, 0, $eq))] = trim(substr($line, $eq + 1));
        }

        return new self($props);
    }

    private static function readConfigText(string $location): string
    {
        if (is_file($location)) {
            $text = file_get_contents($location);
            return $text === false ? '' : $text;
        }
        $resource = dirname(__DIR__, 2) . '/resources/' . $location;
        if (is_file($resource)) {
            $text = file_get_contents($resource);
            return $text === false ? '' : $text;
        }
        if ($location === self::DEFAULT_CONFIG_FILE) {
            return '';
        }
        throw new RuntimeException('未找到配置文件: ' . $location);
    }

    public function gatewayUrl(): string
    {
        $url = $this->value('kjpay.gateway.url', 'http://127.0.0.1:9000', 'KJPAY_GATEWAY_URL');

        return rtrim($url, '/');
    }

    public function merchantNo(): string
    {
        return $this->value('kjpay.merchant.no', 'M20240001', 'KJPAY_MERCHANT_NO');
    }

    public function keyVersion(): string
    {
        return $this->value('kjpay.merchant.key-version', '1', 'KJPAY_KEY_VERSION');
    }

    public function platformPublicKeyPem(): string
    {
        return $this->value(
            'kjpay.cert.platform-public-key',
            'cert/platform-rsa-public.pem',
            'KJPAY_PLATFORM_PUBLIC_PEM'
        );
    }

    public function merchantPrivateKeyPem(): string
    {
        return $this->value(
            'kjpay.cert.merchant-private-key',
            'cert/merchant-rsa-private.pem',
            'KJPAY_MERCHANT_PRIVATE_PEM'
        );
    }

    public function notifySecret(): string
    {
        return $this->value('kjpay.notify.secret', '', 'KJPAY_NOTIFY_SECRET');
    }

    public function connectTimeoutMs(): int
    {
        return (int) $this->value('kjpay.http.connect-timeout-ms', '10000', null);
    }

    public function readTimeoutMs(): int
    {
        return (int) $this->value('kjpay.http.read-timeout-ms', '30000', null);
    }

    public function resolvePath(string $location): string
    {
        if (is_file($location)) {
            return $location;
        }
        $resource = dirname(__DIR__, 2) . '/resources/' . ltrim($location, '/');
        if (is_file($resource)) {
            return $resource;
        }

        return $location;
    }

    public function newCrypto(): EnvelopeCrypto
    {
        return new EnvelopeCrypto(
            PemKeyLoader::readPublicKeyPem($this->resolvePath($this->platformPublicKeyPem())),
            PemKeyLoader::readPrivateKeyPem($this->resolvePath($this->merchantPrivateKeyPem())),
            $this->merchantNo(),
            $this->keyVersion()
        );
    }

    private function value(string $key, string $fallback, ?string $envName): string
    {
        if ($envName !== null) {
            $env = getenv($envName);
            if (is_string($env) && trim($env) !== '') {
                return trim($env);
            }
        }
        $configured = $this->values[$key] ?? null;
        if ($configured === null || trim($configured) === '') {
            return $fallback;
        }

        return trim($configured);
    }
}
