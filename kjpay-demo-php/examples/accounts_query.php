#!/usr/bin/env php
<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\Client;
use Kjpay\Demo\Transport\GatewayClient;

try {
    $config = DemoConfig::load();
    $client = new Client(new GatewayClient($config, $config->newCrypto()));
    echo $client->accountsQuery(), PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 账户查询失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}
