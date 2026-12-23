# kjpay-demo-python

商户 OpenAPI（全球付款）Python SDK + Demo。默认 **RSA2 + AES-256-GCM**，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

## 安装

```bash
cd kjpay-demo-python
python3 -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]"
```

## 测试与联调

先读[全球付款联调指南](../docs/openapi-examples.md)，配置测试网关和密钥。下方命令按需单独执行，写入类示例已注释。`PROFILE` 指向仓库外的[收款人资料](../docs/beneficiary.example.json)副本，`SID` 为审核通过的收款人编号，`BANK_ACCOUNT` 为完整测试账号，`ORDER_NO` 为出款订单号。下单可能触发真实付款，重试同一笔时复用原幂等键和业务参数。

```bash
python -m pytest
python examples/accounts_query.py
python examples/banks_query.py company USD
python examples/beneficiary_required_details.py company USD US US
# python examples/beneficiary_create.py "$PROFILE"
python examples/beneficiary_query.py "$SID"
python examples/beneficiary_list.py 0 10 1
# python examples/beneficiary_update.py "$SID" "$PROFILE"
# python examples/file_upload.py "$HOME/test-proof.pdf"
python examples/payout_quote.py "$SID" 12.34 USD
# KJPAY_IDEMPOTENCY_KEY='test-order-001' python examples/payout_create.py "$SID" "$BANK_ACCOUNT" 12.34 USD
python examples/payout_query.py "$ORDER_NO" false
python examples/payout_list.py 0 10 COMPLETED
# 传入通知原文、时间戳和收到的签名，密钥从 KJPAY_NOTIFY_SECRET 读取
python examples/notify_verify.py "$TIMESTAMP" "$BODY" "$SIGN_HEX"
```

配置默认读 `kjpay_demo/resources/kjpay-demo.properties`，可用环境变量覆盖。
