# kjpay-demo-go · 商户 OpenAPI（全球付款）Go SDK

演示商户如何通过 **kjpay-gateway-api** 调用全球付款 OpenAPI：业务明文 JSON 按网关约定封装为 **RSA2 + AES-256-GCM** 信封发送，响应信封验签解密后得到业务 JSON。

算法与 [`docs/openapi-merchant.md`](../docs/openapi-merchant.md)、`kjpay-demo-java` 及网关 `RsaAesCryptoStrategy` 对齐（RSA-OAEP-SHA256 / MGF1-SHA256、AES-GCM IV(12)‖密文‖tag、RSA2 签名串按 key ASCII 升序）。

本模块仅实现 **RSA2 + AES**，不包含国密 SM2/SM4 路径。

## 包结构

```
kjpay-demo-go/
├── config/          # 配置：properties + 环境变量
├── crypto/          # 信封、AES-GCM、RSA 信封、RSA2 签名、PEM 加载
├── transport/       # GatewayClient HTTP 通信
├── openapi/         # 路径常量与 Client（银行/账户/收款人/出款）
├── upload/          # multipart 文件上传（请求头 RSA2 签名）
├── notify/          # 出款通知 HMAC-SHA256 验签
└── cmd/             # 可执行示例
```

## 配置

优先级：**环境变量 > `kjpay-demo.properties` > 内置默认**。

默认读取同级目录 `../kjpay-demo-java/src/main/resources/kjpay-demo.properties`，证书默认：

- `../kjpay-demo-java/src/main/resources/cert/platform-rsa-public.pem`
- `../kjpay-demo-java/src/main/resources/cert/merchant-rsa-private.pem`

| 环境变量 | 说明 |
|----------|------|
| `KJPAY_GATEWAY_URL` | 网关根地址，默认 `http://127.0.0.1:9000` |
| `KJPAY_MERCHANT_NO` | 商户号 |
| `KJPAY_KEY_VERSION` | 密钥版本 |
| `KJPAY_PLATFORM_PUBLIC_PEM` | 平台 RSA 公钥 PEM 路径 |
| `KJPAY_MERCHANT_PRIVATE_PEM` | 商户 RSA 私钥 PEM 路径 |
| `KJPAY_NOTIFY_SECRET` | 出款通知 HMAC 密钥 |
| `KJPAY_CONFIG_FILE` | 指定 properties 文件路径 |
| `KJPAY_HTTP_CONNECT_TIMEOUT_MS` / `KJPAY_HTTP_READ_TIMEOUT_MS` | HTTP 超时 |

## 运行示例

在 `kjpay-demo-go` 目录下：

```bash
go test ./...

# 账户查询
go run ./cmd/accounts_query

# 出款询价
go run ./cmd/payout_quote <beneficiaryId> [amount] [buyCurrency]

# 出款下单
go run ./cmd/payout_create <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]

# 出款查单
go run ./cmd/payout_query <orderNo>

# 本地校验通知签名（无 HTTP）
go run ./cmd/notify_verify <notifySecret> <timestamp> '<bodyJson>' <signHex>
```

联调前请确保网关可达，且商户公钥、来源 IP 白名单已在网关配置。

## 代码示例

```go
cfg, _ := config.Load()
enc, _ := cfg.NewCrypto()
gw := transport.NewGatewayClient(cfg.GatewayURL, enc, cfg.ConnectTimeout, cfg.ReadTimeout)
api := openapi.NewClient(gw)

body, err := api.AccountsQuery()
```

文件上传：

```go
up, _ := upload.New(cfg)
resp, err := up.Upload("/path/to/file.pdf")
```

通知验签：

```go
ok := notify.Verify(secret, timestamp, rawBody, signHex)
```