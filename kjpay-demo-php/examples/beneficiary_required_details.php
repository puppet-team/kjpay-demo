#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 收款人必填字段
run($argv, 4, 5, '<individual|company> <currency> <beneficiaryCountry> <bankCountry> [bankId]', function (DemoConfig $config, array $args): string {
    return client($config)->beneficiariesRequiredDetails(...$args);
});
