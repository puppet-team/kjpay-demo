#!/usr/bin/env php
<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\Client;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 2) {
    fwrite(STDERR, "用法: payout_query.php <orderNo> [sync=true|false]\n");
    exit(2);
}

$sync = true;
if (isset($argv[2])) {
    $sync = filter_var($argv[2], FILTER_VALIDATE_BOOLEAN);
}

try {
    $config = DemoConfig::load();
    $client = new Client(new GatewayClient($config, $config->newCrypto()));
    echo $client->payoutsQueryByOrderNo($argv[1], $sync), PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 出款查询失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}
