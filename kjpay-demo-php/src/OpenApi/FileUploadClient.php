<?php

declare(strict_types=1);

namespace Kjpay\Demo\OpenApi;

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\Crypto\RsaSigner;
use RuntimeException;

/**
 * OpenAPI 文件上传：multipart + 头签名。
 */
final class FileUploadClient
{
    public function __construct(
        private readonly DemoConfig $config,
        private readonly string $merchantPrivateKeyPem,
    ) {
    }

    public static function fromConfig(DemoConfig $config): self
    {
        return new self($config, $config->merchantPrivateKeyPem());
    }

    public function upload(string $filePath): string
    {
        if (!is_file($filePath)) {
            throw new RuntimeException('文件不存在: ' . $filePath);
        }
        $path = OpenApiPaths::FILES_UPLOAD;
        $timestamp = (string) (int) (microtime(true) * 1000);
        $nonce = bin2hex(random_bytes(16));
        $signFields = [
            'merchantNo' => $this->config->merchantNo(),
            'nonce' => $nonce,
            'path' => $path,
            'timestamp' => $timestamp,
        ];
        $sign = RsaSigner::sign($this->merchantPrivateKeyPem, RsaSigner::canonical($signFields));

        $filename = basename($filePath);
        $mime = 'application/octet-stream';
        $cfile = new \CURLFile($filePath, $mime, $filename);

        $ch = curl_init($this->config->gatewayUrl() . $path);
        if ($ch === false) {
            throw new RuntimeException('curl 初始化失败');
        }
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_POSTFIELDS => ['file' => $cfile],
            CURLOPT_HTTPHEADER => [
                'X-Kjpay-Merchant-No: ' . $this->config->merchantNo(),
                'X-Kjpay-Timestamp: ' . $timestamp,
                'X-Kjpay-Nonce: ' . $nonce,
                'X-Kjpay-Sign: ' . $sign,
            ],
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CONNECTTIMEOUT_MS => $this->config->connectTimeoutMs(),
            CURLOPT_TIMEOUT_MS => $this->config->readTimeoutMs(),
        ]);
        fwrite(STDOUT, '--> POST ' . $this->config->gatewayUrl() . $path . ' file=' . $filename . "\n");
        $response = curl_exec($ch);
        $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        if ($response === false) {
            $err = curl_error($ch);
            curl_close($ch);
            throw new RuntimeException('上传失败: ' . $err);
        }
        curl_close($ch);
        fwrite(STDOUT, "<-- HTTP {$status}\n");

        return $response;
    }
}