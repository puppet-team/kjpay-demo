#!/usr/bin/env php
<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\Notify\NotifyHmacVerifier;

if ($argc < 3) {
    fwrite(STDERR, "用法: notify_verify.php <timestamp> <bodyJson> [signHex]\n");
    exit(2);
}

$config = DemoConfig::load();
$secret = $config->notifySecret();
$ts = $argv[1];
$body = $argv[2];
if (isset($argv[3])) {
    $sign = $argv[3];
} else {
    $sign = NotifyHmacVerifier::hmacSha256Hex($secret, $ts . "\n" . $body);
    echo 'computedSign=' . $sign, PHP_EOL;
}
$ok = NotifyHmacVerifier::verify($secret, $ts, $body, $sign);
echo 'verify=' . ($ok ? 'true' : 'false'), PHP_EOL;
exit($ok ? 0 : 1);
