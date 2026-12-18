# kjpay-demo-python

商户 **OpenAPI（全球付款）** Python 演示 SDK，算法与 `kjpay-demo-java` 及 [`docs/openapi-merchant.md`](../docs/openapi-merchant.md) 一致，仅实现 **RSA2 + AES-256-GCM**（路径前缀 `/api/rsa/openapi/v1/**`）。

## 能力概览

| 模块 | 说明 |
|------|------|
| `kjpay_demo.crypto` | AES-GCM、RSA-OAEP(SHA-256)、RSA2 签名、信封组包/拆包 |
| `kjpay_demo.transport` | `GatewayClient`：业务 JSON ↔ 信封 ↔ HTTP POST |
| `kjpay_demo.openapi` | 九个 JSON 接口 + 文件上传（头签名 multipart） |
| `kjpay_demo.notify` | 出款通知 HMAC-SHA256 验签 |
| `kjpay_demo.config` | `kjpay-demo.properties` / 环境变量加载 |

## 环境要求

- Python 3.9+
- 依赖：`cryptography`、`httpx`（见 `requirements.txt`）

## 安装

```bash
cd kjpay-demo-python
python3 -m venv .venv
source .venv/bin/activate
pip install -e ".[dev]"
```

## 配置

默认读取包内 `kjpay_demo/resources/kjpay-demo.properties`，证书在同目录 `cert/` 下。

优先级：**环境变量 > 配置文件 > 内置默认**。

| 配置项 | 环境变量 |
|--------|----------|
| `kjpay.gateway.url` | `KJPAY_GATEWAY_URL` |
| `kjpay.merchant.no` | `KJPAY_MERCHANT_NO` |
| `kjpay.merchant.key-version` | `KJPAY_KEY_VERSION` |
| `kjpay.cert.platform-public-key` | `KJPAY_PLATFORM_PUBLIC_PEM` |
| `kjpay.cert.merchant-private-key` | `KJPAY_MERCHANT_PRIVATE_PEM` |
| `kjpay.merchant.notify-secret` | `KJPAY_NOTIFY_SECRET` |

也可用 `KJPAY_DEMO_CONFIG=/path/to/kjpay-demo.properties` 指定外部配置文件。

## 快速调用

```python
from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient

config = DemoConfig.load()
gw = GatewayClient(config, config.new_crypto())
try:
    api = OpenApiClient(gw)
    print(api.accounts_query())
finally:
    gw.close()
```

## 示例脚本

在 `examples/` 目录：

```bash
python examples/accounts_query.py
python examples/payout_quote.py
python examples/payout_query.py <orderNo>
python examples/notify_verify.py <secret> <timestamp> '<body>' <signHex>
python examples/envelope_tool.py seal '{"merchantOrderNo":"M1"}'
python examples/file_upload.py /path/to/file.pdf
```

## 离线测试

不依赖网关进程：

```bash
pytest -q
```

## 加解密要点（与网关一致）

- 会话密钥 32 字节；`data` 明文为 `IV(12) ‖ 密文 ‖ tag(16)` 再 Base64
- 数字信封：`RSA/ECB/OAEP`，哈希与 MGF1 均为 SHA-256
- 签名：`SHA256withRSA`（PKCS#1 v1.5），`signType=RSA2`
- 签名串：除 `sign` 外非空字段按 key ASCII 升序 `k=v` 用 `&` 连接，不做 URL 编码

## 文件上传

不走 JSON 信封，请求头：

- `X-Kjpay-Merchant-No` / `X-Kjpay-Timestamp` / `X-Kjpay-Nonce` / `X-Kjpay-Sign`

签名串：`merchantNo=...&nonce=...&path=/api/rsa/openapi/v1/files/upload&timestamp=...`

## 出款通知

验签内容：`timestamp + "\n" + body`，HMAC-SHA256，密钥为平台下发的 notify secret；`X-Kjpay-Notify-Sign` 为小写 hex。

正式接入请替换商户号与密钥，勿将私钥提交进仓库。