#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;

// 更新收款人完整资料
run($argv, 2, 2, '<sid> <profile.json>', function (DemoConfig $config, array $args): string {
    return client($config)->beneficiariesUpdate($args[0], profile($args[1]));
});
