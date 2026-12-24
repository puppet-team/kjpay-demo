#!/usr/bin/env php
<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\Client;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 3 || $argc > 5) {
    fwrite(STDERR, "用法: payout_create.php <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]\n");
    exit(2);
}

$amount = $argv[3] ?? '100.00';
$buyCurrency = $argv[4] ?? 'USD';

try {
    $config = DemoConfig::load();
    $client = new Client(new GatewayClient($config, $config->newCrypto()));
    $key = getenv('KJPAY_IDEMPOTENCY_KEY');
    if ($key === false || trim($key) === '') {
        $key = 'demo-' . bin2hex(random_bytes(16));
    }
    fwrite(STDERR, 'idempotencyKey=' . $key . PHP_EOL);
    echo $client->payoutsCreate([
        'amount' => $amount,
        'buyCurrency' => $buyCurrency,
        'beneficiaryId' => $argv[1],
        'bankAccountNumber' => $argv[2],
        'reason' => 'COMPUTER_SERVICES',
        'idempotencyKey' => $key,
        'tradePic' => getenv('KJPAY_TRADE_PIC') ?: null,
        'feeAccountId' => getenv('KJPAY_FEE_ACCOUNT_ID') ?: null,
        'fxMode' => 'DESTINATION_AMOUNT',
        'chargeType' => 'ours',
    ]), PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 出款下单失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}
