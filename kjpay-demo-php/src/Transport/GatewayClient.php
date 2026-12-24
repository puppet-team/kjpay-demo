<?php

declare(strict_types=1);

namespace Kjpay\Demo\Transport;

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\Crypto\EnvelopeCrypto;
use Kjpay\Demo\Param\JsonParam;
use RuntimeException;

final class GatewayClient
{
    private readonly string $baseUrl;

    public function __construct(
        private readonly DemoConfig $config,
        private readonly EnvelopeCrypto $crypto,
    ) {
        $this->baseUrl = $config->gatewayUrl();
    }

    public function call(string $path, JsonParam|string $param): string
    {
        $plain = $param instanceof JsonParam ? $param->plainJson() : $param;
        $body = EnvelopeCrypto::toJson($this->crypto->seal($plain));
        $url = $this->baseUrl . $path;
        echo '--> POST ' . $url . PHP_EOL;
        echo '    信封: ' . self::abbreviate($body) . PHP_EOL;

        $ch = curl_init($url);
        if ($ch === false) {
            throw new RuntimeException('curl_init 失败');
        }
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_HTTPHEADER => ['Content-Type: application/json'],
            CURLOPT_POSTFIELDS => $body,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_FOLLOWLOCATION => false,
            CURLOPT_CONNECTTIMEOUT_MS => $this->config->connectTimeoutMs(),
            CURLOPT_TIMEOUT_MS => $this->config->readTimeoutMs(),
        ]);
        $responseBody = curl_exec($ch);
        $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        if ($responseBody === false) {
            $err = curl_error($ch);
            curl_close($ch);
            throw new RuntimeException('HTTP 请求失败: ' . $err);
        }
        curl_close($ch);
        echo '<-- HTTP ' . $status . PHP_EOL;
        if ($status !== 200) {
            return $responseBody;
        }

        return $this->crypto->openResponse($responseBody);
    }

    public function baseUrl(): string
    {
        return $this->baseUrl;
    }

    private static function abbreviate(string $json): string
    {
        return strlen($json) <= 400 ? $json : substr($json, 0, 400) . '...(' . strlen($json) . ' chars)';
    }
}
