# kjpay-demo-go

商户 OpenAPI（全球付款）Go SDK + Demo。默认 **RSA2 + AES-256-GCM** 信封，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

## 结构

| 包 | 说明 |
|----|------|
| `crypto` | AES-GCM / RSA-OAEP / RSA2 签名 / 信封 |
| `transport` | 网关 HTTP 通信 |
| `openapi` | 业务 API 门面 + 路径常量 |
| `upload` | 文件上传头签名 |
| `notify` | 出款通知 HMAC 验签 |
| `cmd/*` | 可运行 Demo |

## 配置

默认读 `resources/kjpay-demo.properties`，可用环境变量覆盖（`KJPAY_GATEWAY_URL`、`KJPAY_MERCHANT_NO`、`KJPAY_KEY_VERSION`、`KJPAY_PLATFORM_PUBLIC_PEM`、`KJPAY_MERCHANT_PRIVATE_PEM`、`KJPAY_NOTIFY_SECRET`）。

## 测试 / 运行

```bash
cd kjpay-demo-go
go test ./...
go run ./cmd/accounts_query
go run ./cmd/payout_create -- <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]
go run ./cmd/notify_verify -- <timestamp> '<bodyJson>'
```
