<?php

declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\OpenApiClient;
use Kjpay\Demo\Transport\GatewayClient;

try {
    $config = DemoConfig::load(getenv('KJPAY_DEMO_CONFIG') ?: null);
    $client = GatewayClient::fromConfig($config);
    echo (new OpenApiClient($client))->accountsQuery();
    echo PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 账户查询失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}