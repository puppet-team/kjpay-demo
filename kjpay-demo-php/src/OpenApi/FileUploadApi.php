<?php

declare(strict_types=1);

namespace Kjpay\Demo\OpenApi;

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\Crypto\PemKeyLoader;
use Kjpay\Demo\Crypto\RsaSigner;
use RuntimeException;

/** OpenAPI 文件上传：multipart + 头签名。 */
final class FileUploadApi
{
    private readonly string $merchantPrivateKeyPem;

    public function __construct(private readonly DemoConfig $config)
    {
        $this->merchantPrivateKeyPem = PemKeyLoader::readPrivateKeyPem(
            $config->resolvePath($config->merchantPrivateKeyPem())
        );
    }

    public function upload(string $file): string
    {
        if (!is_file($file)) {
            throw new RuntimeException('文件不存在: ' . $file);
        }
        $path = Paths::FILES_UPLOAD;
        $timestamp = (string) (int) (microtime(true) * 1000);
        $nonce = bin2hex(random_bytes(16));
        $sign = RsaSigner::sign($this->merchantPrivateKeyPem, RsaSigner::canonical([
            'merchantNo' => $this->config->merchantNo(),
            'nonce' => $nonce,
            'path' => $path,
            'timestamp' => $timestamp,
        ]));

        $boundary = '----kjpay' . bin2hex(random_bytes(8));
        $fileBytes = file_get_contents($file);
        if ($fileBytes === false) {
            throw new RuntimeException('读取文件失败: ' . $file);
        }
        $filename = basename($file);
        $body = self::buildMultipart($boundary, $filename, $fileBytes);
        $url = $this->config->gatewayUrl() . $path;

        echo '--> POST ' . $url . ' file=' . $filename . PHP_EOL;
        $ch = curl_init($url);
        if ($ch === false) {
            throw new RuntimeException('curl_init 失败');
        }
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_HTTPHEADER => [
                'Content-Type: multipart/form-data; boundary=' . $boundary,
                'X-Kjpay-Merchant-No: ' . $this->config->merchantNo(),
                'X-Kjpay-Timestamp: ' . $timestamp,
                'X-Kjpay-Nonce: ' . $nonce,
                'X-Kjpay-Sign: ' . $sign,
            ],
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

        return $responseBody;
    }

    private static function buildMultipart(string $boundary, string $filename, string $fileBytes): string
    {
        return '--' . $boundary . "\r\n"
            . 'Content-Disposition: form-data; name="file"; filename="' . $filename . "\"\r\n"
            . "Content-Type: application/octet-stream\r\n\r\n"
            . $fileBytes
            . "\r\n--" . $boundary . "--\r\n";
    }
}
