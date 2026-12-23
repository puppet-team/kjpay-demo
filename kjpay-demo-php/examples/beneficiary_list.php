#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 收付款人分页查询
run($argv, 0, 3, '[page] [size] [1|2]', function (DemoConfig $config, array $args): string {
    [$page, $size] = pagination($args);
    return client($config)->beneficiariesQueryPage($page, $size, $args[2] ?? null);
});
