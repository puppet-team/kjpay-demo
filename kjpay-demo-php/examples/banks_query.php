#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 银行查询
run($argv, 2, 2, '<individual|company> <currency>', function (DemoConfig $config, array $args): string {
    return client($config)->banksQuery(...$args);
});
