#!/usr/bin/env php
<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\Client;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 2 || $argc > 4) {
    fwrite(STDERR, "用法: payout_quote.php <beneficiaryId> [amount] [buyCurrency]\n");
    exit(2);
}

$amount = $argv[2] ?? '100.00';
$buyCurrency = $argv[3] ?? 'USD';

try {
    $config = DemoConfig::load();
    $client = new Client(new GatewayClient($config, $config->newCrypto()));
    echo $client->payoutsQuote([
        'amount' => $amount,
        'buyCurrency' => $buyCurrency,
        'beneficiaryId' => $argv[1],
        'fxMode' => 'DESTINATION_AMOUNT',
    ]), PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 出款询价失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}
