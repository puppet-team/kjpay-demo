# 商户 OpenAPI（全球付款）SDK 契约

[全球付款联调指南](openapi-examples.md)覆盖 10 个商户接口，提供 Java、Go、Python、PHP 的运行命令、收款人模板和本地模拟网关测试。

商户经 **kjpay-gateway-api** 调用，路径前缀决定算法：

| 前缀 | signType | encryptType |
|------|----------|-------------|
| `/api/rsa/openapi/v1/**` | RSA2 | AES |
| `/api/sm/openapi/v1/**` | SM2 | SM4 |

本仓库各语言 Demo 默认实现 **RSA2 + AES-256-GCM**（与现有 `kjpay-demo-java` 印尼接口一致）。

## 业务接口（均为 POST）

| 能力 | 网关路径 |
|------|----------|
| 银行查询 | `/api/rsa/openapi/v1/banks/query` |
| 账户查询 | `/api/rsa/openapi/v1/accounts/query` |
| 收款人必填字段 | `/api/rsa/openapi/v1/beneficiaries/required-details` |
| 创建收款人 | `/api/rsa/openapi/v1/beneficiaries` |
| 查询收款人 | `/api/rsa/openapi/v1/beneficiaries/query` |
| 更新收款人 | `/api/rsa/openapi/v1/beneficiaries/update` |
| 出款询价 | `/api/rsa/openapi/v1/payouts/quote` |
| 出款下单 | `/api/rsa/openapi/v1/payouts` |
| 出款查询 | `/api/rsa/openapi/v1/payouts/query` |
| 文件上传 | `/api/rsa/openapi/v1/files/upload`（multipart，头签名） |

## JSON 信封

请求字段：`merchantNo` / `version=1.0` / `encryptType` / `signType` / `keyVersion` /
`timestamp`(ms) / `nonce` / `data`(Base64) / `key`(Base64) / `sign`(Base64)。

签名串：除 `sign` 外非空字段 ASCII 升序 `k=v` 用 `&` 连接，UTF-8，**不** URL 编码。

- AES：会话密钥 32 字节；密文 = `IV(12) || ciphertext+tag`
- 数字信封：RSA-OAEP-SHA256（MGF1-SHA256）加密会话密钥（平台公钥）
- 签名：SHA256withRSA（商户私钥）
- 网关成功 `code=0000`；内层业务 `R` 成功 `code=200`

## 文件上传头签名

头：`X-Kjpay-Merchant-No` / `X-Kjpay-Timestamp` / `X-Kjpay-Nonce` / `X-Kjpay-Sign`

签名串：`merchantNo=...&nonce=...&path=/api/rsa/openapi/v1/files/upload&timestamp=...`

## 出款通知 HMAC

头：`X-Kjpay-Notify-Timestamp` / `X-Kjpay-Notify-Sign`（hex）等。

签名内容：`timestamp + "\n" + body`，算法 HMAC-SHA256，密钥为 notify secret。
HTTP 2xx 表示成功。
