# kjpay-demo-php

商户 OpenAPI（全球付款）PHP SDK + Demo。默认 **RSA2 + AES-256-GCM**，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

## 安装

```bash
cd kjpay-demo-php
composer install
```

## 测试 / Demo

```bash
vendor/bin/phpunit
php examples/accounts_query.php
php examples/payout_create.php <beneficiaryId> <bankAccountNumber>
php examples/notify_verify.php <timestamp> '<bodyJson>'
```

配置默认读 `resources/kjpay-demo.properties`，可用环境变量覆盖。
