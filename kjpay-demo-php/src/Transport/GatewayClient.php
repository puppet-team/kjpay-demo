<?php

declare(strict_types=1);

namespace Kjpay\Demo\Transport;

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\Crypto\EnvelopeCrypto;
use RuntimeException;

/**
 * 业务明文 JSON → 信封 → HTTP POST → 解密响应。
 */
final class GatewayClient
{
    public function __construct(
        private readonly string $baseUrl,
        private readonly EnvelopeCrypto $crypto,
        private readonly int $connectTimeoutMs,
        private readonly int $readTimeoutMs,
    ) {
    }

    public static function fromConfig(DemoConfig $config): self
    {
        return new self(
            $config->gatewayUrl(),
            $config->newCrypto(),
            $config->connectTimeoutMs(),
            $config->readTimeoutMs()
        );
    }

    public function call(string $path, string $plainJson): string
    {
        $body = EnvelopeCrypto::toJson($this->crypto->seal($plainJson));
        fwrite(STDOUT, "--> POST {$this->baseUrl}{$path}\n");
        fwrite(STDOUT, '    信封: ' . self::abbreviate($body) . "\n");

        $ch = curl_init($this->baseUrl . $path);
        if ($ch === false) {
            throw new RuntimeException('curl 初始化失败');
        }
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_POSTFIELDS => $body,
            CURLOPT_HTTPHEADER => ['Content-Type: application/json'],
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CONNECTTIMEOUT_MS => $this->connectTimeoutMs,
            CURLOPT_TIMEOUT_MS => $this->readTimeoutMs,
        ]);
        $response = curl_exec($ch);
        $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        if ($response === false) {
            $err = curl_error($ch);
            curl_close($ch);
            throw new RuntimeException('HTTP 请求失败: ' . $err);
        }
        curl_close($ch);

        fwrite(STDOUT, "<-- HTTP {$status}\n");
        if ($status !== 200) {
            return $response;
        }

        return $this->crypto->openResponse($response);
    }

    public function callMap(string $path, array $fields): string
    {
        return $this->call($path, EnvelopeCrypto::compactPlainJson($fields));
    }

    private static function abbreviate(string $json): string
    {
        return strlen($json) <= 400 ? $json : substr($json, 0, 400) . '...(' . strlen($json) . ' chars)';
    }
}