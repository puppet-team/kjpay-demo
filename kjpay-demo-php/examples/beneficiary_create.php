#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 创建收款人
run($argv, 1, 1, '<profile.json>', function (DemoConfig $config, array $args): string {
    return client($config)->beneficiariesCreate(profile($args[0]));
});
