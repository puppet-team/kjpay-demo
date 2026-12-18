<?php

declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\OpenApiClient;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 2) {
    fwrite(STDERR, "用法: php payout_query.php <orderNo> [sync=1]\n");
    exit(2);
}

$orderNo = $argv[1];
$sync = !isset($argv[2]) || $argv[2] !== '0';

try {
    $config = DemoConfig::load(getenv('KJPAY_DEMO_CONFIG') ?: null);
    $client = GatewayClient::fromConfig($config);
    echo (new OpenApiClient($client))->payoutsQueryByOrderNo($orderNo, $sync);
    echo PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 出款查询失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}