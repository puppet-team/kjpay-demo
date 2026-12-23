<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\Client;
use Kjpay\Demo\Transport\GatewayClient;

function profile(string $path): array
{
    if (!is_file($path) || ($json = file_get_contents($path)) === false) {
        throw new RuntimeException('无法读取资料文件 ' . $path);
    }
    $data = json_decode($json, true, 512, JSON_THROW_ON_ERROR);
    if (!is_array($data) || array_is_list($data) || array_key_exists('profile', $data) || array_key_exists('sid', $data)) {
        throw new InvalidArgumentException('请提供完整的收款人 JSON 对象，不含 sid 或 profile 外层');
    }
    return $data;
}

function pagination(array $args): array
{
    $page = filter_var($args[0] ?? 0, FILTER_VALIDATE_INT);
    $size = filter_var($args[1] ?? 10, FILTER_VALIDATE_INT);
    if ($page === false || $page < 0 || $size === false || $size < 1 || $size > 100) {
        throw new InvalidArgumentException('page 从 0 开始，size 应为 1 到 100');
    }
    return [$page, $size];
}

function client(DemoConfig $config): Client
{
    return new Client(new GatewayClient($config, $config->newCrypto()));
}

function run(array $argv, int $min, int $max, string $usage, callable $send): void
{
    $args = array_slice($argv, 1);
    if (count($args) < $min || count($args) > $max || in_array('', array_map('trim', $args), true)) {
        fwrite(STDERR, '用法: ' . basename($argv[0]) . ' ' . $usage . PHP_EOL);
        exit(2);
    }
    try {
        echo $send(DemoConfig::load(), $args), PHP_EOL;
    } catch (Throwable $e) {
        fwrite(STDERR, 'OpenAPI 调用失败: ' . $e->getMessage() . PHP_EOL);
        exit(1);
    }
}
