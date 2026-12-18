# kjpay-demo-php

KJPay 商户 **OpenAPI 全球付款** PHP 8.1+ 示例 SDK，算法与 `kjpay-demo-java` 一致：

- **RSA2**（SHA256withRSA）信封签名
- **AES-256-GCM** 业务体加密（`IV(12) ‖ 密文 ‖ tag(16)`）
- **RSA-OAEP**（SHA-256 / MGF1-SHA-256）数字信封
- 文件上传：**头签名**（`merchantNo` / `nonce` / `path` / `timestamp`）
- 出款通知：**HMAC-SHA256**（`timestamp + "\n" + body`）

契约说明见仓库根目录 [`docs/openapi-merchant.md`](../docs/openapi-merchant.md)。

## 环境要求

- PHP 8.1+
- 扩展：`openssl`、`curl`、`json`
- Composer 2.x

## 安装

```bash
cd kjpay-demo-php
composer install
```

## 配置

1. 复制 `config.example.ini` 为 `kjpay-demo.ini`（或在环境变量中覆盖各项）。
2. 默认 PEM 路径指向同仓库 Java Demo：

   `../kjpay-demo-java/src/main/resources/cert/`

3. 常用环境变量（优先级高于 ini）：

| 环境变量 | 含义 |
|---------|------|
| `KJPAY_GATEWAY_URL` | 网关地址 |
| `KJPAY_MERCHANT_NO` | 商户号 |
| `KJPAY_KEY_VERSION` | 密钥版本 |
| `KJPAY_PLATFORM_PUBLIC_PEM` | 平台公钥文件路径 |
| `KJPAY_MERCHANT_PRIVATE_PEM` | 商户私钥文件路径 |
| `KJPAY_DEMO_CONFIG` | ini 文件路径 |
| `KJPAY_NOTIFY_SECRET` | 通知验签密钥 |

## 运行示例

需本地或联调环境已启动 **kjpay-gateway-api**，且商户号、证书、IP 白名单已配置。

```bash
# 账户查询
php examples/accounts_query.php

# 出款询价
php examples/payout_quote.php <beneficiaryId> 100.00 USD

# 出款下单
php examples/payout_create.php <orderNo> <beneficiaryId> [quoteId]

# 出款查询
php examples/payout_query.php <orderNo> [sync=1]

# 通知验签（纯本地，无 HTTP）
php examples/notify_verify.php <secret> <timestamp> '<bodyJson>' <signHex>
```

## 离线测试

```bash
composer test
# 或
./vendor/bin/phpunit
```

覆盖 canonical 签名串、通知 HMAC、信封加解密往返（自生成 RSA 密钥对）。

## 目录结构

```
src/Crypto/          # AES-GCM、RSA 信封与签名、信封门面
src/Transport/       # GatewayClient HTTP 调用
src/OpenApi/         # OpenAPI 路径与业务门面、文件上传
src/Notify/          # 出款通知 HMAC 验签
src/Config/          # DemoConfig
examples/            # 可执行示例脚本
tests/               # PHPUnit 离线用例
```

## 接入说明

生产接入可只依赖 `src/` 中的类：构造 `DemoConfig` → `EnvelopeCrypto` / `GatewayClient` / `OpenApiClient`，替换 ini 中的商户号与证书路径即可；**勿将商户私钥提交进版本库**。