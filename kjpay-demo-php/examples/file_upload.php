#!/usr/bin/env php
<?php

declare(strict_types=1);

require __DIR__ . '/_demo.php';

use Kjpay\Demo\Config\DemoConfig;
use Kjpay\Demo\OpenApi\FileUploadApi;

// 上传交易证明
run($argv, 1, 1, '<file>', function (DemoConfig $config, array $args): string {
    return (new FileUploadApi($config))->upload($args[0]);
});
