<?php

declare(strict_types=1);

require dirname(__DIR__) . '/vendor/autoload.php';

$configFile = getenv('KJPAY_DEMO_CONFIG') ?: dirname(__DIR__) . '/kjpay-demo.ini';
if (!is_file($configFile) && is_file(dirname(__DIR__) . '/config.example.ini')) {
    $configFile = dirname(__DIR__) . '/config.example.ini';
}
putenv('KJPAY_DEMO_CONFIG=' . $configFile);