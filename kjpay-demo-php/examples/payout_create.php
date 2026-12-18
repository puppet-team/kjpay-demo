<?php

declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\OpenApiClient;
use Kjpay\Demo\Transport\GatewayClient;

if ($argc < 3) {
    fwrite(STDERR, "用法: php payout_create.php <orderNo> <beneficiaryId> [quoteId]\n");
    exit(2);
}

$orderNo = $argv[1];
$beneficiaryId = $argv[2];
$quoteId = $argv[3] ?? null;

try {
    $config = DemoConfig::load(getenv('KJPAY_DEMO_CONFIG') ?: null);
    $client = GatewayClient::fromConfig($config);
    $req = [
        'orderNo' => $orderNo,
        'beneficiaryId' => $beneficiaryId,
    ];
    if ($quoteId !== null && $quoteId !== '') {
        $req['quoteId'] = $quoteId;
    }
    echo (new OpenApiClient($client))->payoutsCreate($req);
    echo PHP_EOL;
} catch (Throwable $e) {
    fwrite(STDERR, 'OpenAPI 出款下单失败: ' . $e->getMessage() . PHP_EOL);
    exit(1);
}