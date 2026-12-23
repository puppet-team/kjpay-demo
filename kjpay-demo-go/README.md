# kjpay-demo-go

商户 OpenAPI（全球付款）Go SDK + Demo。默认 **RSA2 + AES-256-GCM** 信封，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

需要 Go 1.22 或更高版本，在 `kjpay-demo-go` 目录运行。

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

## 测试与联调

先读[全球付款联调指南](../docs/openapi-examples.md)，配置测试网关和密钥。下方命令按需单独执行，写入类示例已注释。`PROFILE` 指向仓库外的[收款人资料](../docs/beneficiary.example.json)副本，`SID` 为审核通过的收款人编号，`BANK_ACCOUNT` 为完整测试账号，`ORDER_NO` 为出款订单号。下单可能触发真实付款，重试同一笔时复用原幂等键和业务参数。

```bash
go test ./...
go run ./cmd/accounts_query
go run ./cmd/banks_query company USD
go run ./cmd/beneficiary_required_details company USD US US
# go run ./cmd/beneficiary_create "$PROFILE"
go run ./cmd/beneficiary_query "$SID"
go run ./cmd/beneficiary_list 0 10 1
# go run ./cmd/beneficiary_update "$SID" "$PROFILE"
# go run ./cmd/file_upload "$HOME/test-proof.pdf"
go run ./cmd/payout_quote "$SID" 12.34 USD
# KJPAY_IDEMPOTENCY_KEY='test-order-001' go run ./cmd/payout_create "$SID" "$BANK_ACCOUNT" 12.34 USD
go run ./cmd/payout_query "$ORDER_NO" false
go run ./cmd/payout_list 0 10 COMPLETED
# 传入通知原文、时间戳和收到的签名，密钥从 KJPAY_NOTIFY_SECRET 读取
go run ./cmd/notify_verify "$TIMESTAMP" "$BODY" "$SIGN_HEX"
```
