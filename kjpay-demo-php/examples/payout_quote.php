<?php

declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\OpenApiClient;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 2) {
    fwrite(STDERR, "用法: php payout_quote.php <beneficiaryId> [amount] [buyCurrency]\n");
    exit(2);
}

$beneficiaryId = $argv[1];
$amount = $argv[2] ?? '100.00';
$buyCurrency = $argv[3] ?? 'USD';

try {
    $config = DemoConfig::load(getenv('KJPAY_DEMO_CONFIG') ?: null);
    $client = GatewayClient::fromConfig($config);
    $req = [
        'amount' => $amount,
        'buyCurrency' => $buyCurrency,
        'beneficiaryId' => $beneficiaryId,
        'fxMode' => 'DESTINATION_AMOUNT',
    ];
    echo (new OpenApiClient($client))->payoutsQuote($req);
    echo PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 询价失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}