#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 收款人详情
run($argv, 1, 1, '<sid>', function (DemoConfig $config, array $args): string {
    return client($config)->beneficiariesQueryBySid($args[0]);
});
