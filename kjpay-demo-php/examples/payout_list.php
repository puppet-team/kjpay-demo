#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 出款分页查询
run($argv, 0, 3, '[page] [size] [status]', function (DemoConfig $config, array $args): string {
    [$page, $size] = pagination($args);
    return client($config)->payoutsQueryPage($args[2] ?? null, $page, $size);
});
