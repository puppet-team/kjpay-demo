<?php

declare(strict_types=1);

require __DIR__ . '/bootstrap.php';

use Kjpay\Demo\Notify\NotifyHmacVerifier;

if ($argc < 5) {
    fwrite(STDERR, "用法: php notify_verify.php <notifySecret> <timestamp> <bodyJson> <signHex>\n");
    exit(2);
}

$ok = NotifyHmacVerifier::verify($argv[1], $argv[2], $argv[3], $argv[4]);
echo $ok ? "验签通过\n" : "验签失败\n";
exit($ok ? 0 : 1);