<?php

declare(strict_types=1);

namespace Kjpay\Demo\Config;

use Kjpay\Demo\Crypto\EnvelopeCrypto;
use Kjpay\Demo\Crypto\PemKeyLoader;
use RuntimeException;

/**
 * 联调配置：环境变量 &gt; ini 文件 &gt; 默认值。
 */
final class DemoConfig
{
    public const DEFAULT_CONFIG_FILE = 'kjpay-demo.ini';

    /** @var array<string, string> */
    private array $values;

    /**
     * @param array<string, string> $values
     */
    private function __construct(array $values)
    {
        $this->values = $values;
    }

    public static function load(?string $location = null): self
    {
        $path = $location ?? getenv('KJPAY_DEMO_CONFIG') ?: self::DEFAULT_CONFIG_FILE;
        $values = [];
        if (is_file($path)) {
            $parsed = parse_ini_file($path, false, INI_SCANNER_RAW);
            if ($parsed === false) {
                throw new RuntimeException('加载配置失败: ' . $path);
            }
            foreach ($parsed as $k => $v) {
                if (is_string($k) && is_string($v)) {
                    $values[$k] = trim($v);
                }
            }
        } elseif ($location !== null) {
            throw new RuntimeException('未找到配置文件: ' . $path);
        }

        return new self($values);
    }

    public function resolvePath(string $relativeOrAbsolute): string
    {
        if ($relativeOrAbsolute === '' || $relativeOrAbsolute[0] === '/') {
            return $relativeOrAbsolute;
        }
        $base = dirname(realpath(self::DEFAULT_CONFIG_FILE) ?: getcwd() ?: '.');
        $candidate = $base . '/' . $relativeOrAbsolute;
        if (is_file($candidate)) {
            return $candidate;
        }

        return $relativeOrAbsolute;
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

    public function platformPublicKeyPath(): string
    {
        return $this->value(
            'kjpay.cert.platform-public-key',
            '../kjpay-demo-java/src/main/resources/cert/platform-rsa-public.pem',
            'KJPAY_PLATFORM_PUBLIC_PEM'
        );
    }

    public function merchantPrivateKeyPath(): string
    {
        return $this->value(
            'kjpay.cert.merchant-private-key',
            '../kjpay-demo-java/src/main/resources/cert/merchant-rsa-private.pem',
            'KJPAY_MERCHANT_PRIVATE_PEM'
        );
    }

    public function connectTimeoutMs(): int
    {
        return (int) $this->value('kjpay.http.connect-timeout-ms', '10000', null);
    }

    public function readTimeoutMs(): int
    {
        return (int) $this->value('kjpay.http.read-timeout-ms', '30000', null);
    }

    public function notifySecret(): string
    {
        return $this->value('kjpay.notify.secret', '', 'KJPAY_NOTIFY_SECRET');
    }

    public function newCrypto(): EnvelopeCrypto
    {
        $platformPem = PemKeyLoader::readPublicKeyPem($this->resolveCertPath($this->platformPublicKeyPath()));
        $merchantPem = PemKeyLoader::readPrivateKeyPem($this->resolveCertPath($this->merchantPrivateKeyPath()));

        return new EnvelopeCrypto(
            $platformPem,
            $merchantPem,
            $this->merchantNo(),
            $this->keyVersion()
        );
    }

    public function merchantPrivateKeyPem(): string
    {
        return PemKeyLoader::readPrivateKeyPem($this->resolveCertPath($this->merchantPrivateKeyPath()));
    }

    private function resolveCertPath(string $location): string
    {
        if (is_file($location)) {
            return $location;
        }
        $fromCwd = getcwd() . '/' . $location;
        if (is_file($fromCwd)) {
            return $fromCwd;
        }
        $moduleRoot = dirname(__DIR__, 2);
        $fromModule = $moduleRoot . '/' . $location;
        if (is_file($fromModule)) {
            return $fromModule;
        }

        return $location;
    }

    private function value(string $key, string $fallback, ?string $envName): string
    {
        if ($envName !== null) {
            $env = getenv($envName);
            if ($env !== false && $env !== '') {
                return trim($env);
            }
        }
        return $this->values[$key] ?? $fallback;
    }
}