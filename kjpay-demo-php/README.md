# kjpay-demo-php

商户 OpenAPI（全球付款）PHP SDK + Demo。默认 **RSA2 + AES-256-GCM**，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

## 安装

需要 PHP 8.1+、curl 和 openssl 扩展。

```bash
cd kjpay-demo-php
composer install
```

## 测试与联调

先读[全球付款联调指南](../docs/openapi-examples.md)，配置测试网关和密钥。下方命令按需单独执行，写入类示例已注释。`PROFILE` 指向仓库外的[收款人资料](../docs/beneficiary.example.json)副本，`SID` 为审核通过的收款人编号，`BANK_ACCOUNT` 为完整测试账号，`ORDER_NO` 为出款订单号。下单可能触发真实付款，重试同一笔时复用原幂等键和业务参数。

```bash
vendor/bin/phpunit
php examples/accounts_query.php
php examples/banks_query.php company USD
php examples/beneficiary_required_details.php company USD US US
# php examples/beneficiary_create.php "$PROFILE"
php examples/beneficiary_query.php "$SID"
php examples/beneficiary_list.php 0 10 1
# php examples/beneficiary_update.php "$SID" "$PROFILE"
# php examples/file_upload.php "$HOME/test-proof.pdf"
php examples/payout_quote.php "$SID" 12.34 USD
# KJPAY_IDEMPOTENCY_KEY='test-order-001' php examples/payout_create.php "$SID" "$BANK_ACCOUNT" 12.34 USD
php examples/payout_query.php "$ORDER_NO" false
php examples/payout_list.php 0 10 COMPLETED
# 传入通知原文、时间戳和收到的签名，密钥从 KJPAY_NOTIFY_SECRET 读取
php examples/notify_verify.php "$TIMESTAMP" "$BODY" "$SIGN_HEX"
```

配置默认读 `resources/kjpay-demo.properties`，可用环境变量覆盖。
