# kjpay-demo-python

商户 OpenAPI（全球付款）Python SDK + Demo。默认 **RSA2 + AES-256-GCM**，契约见 [../docs/openapi-merchant.md](../docs/openapi-merchant.md)。

## 安装

```bash
cd kjpay-demo-python
python3 -m venv .venv && source .venv/bin/activate
pip install -e ".[dev]"
```

## 测试 / Demo

```bash
pytest
python examples/accounts_query.py
python examples/payout_create.py <beneficiaryId> <bankAccountNumber>
python examples/notify_verify.py <timestamp> '<bodyJson>'
```

配置默认读 `kjpay_demo/resources/kjpay-demo.properties`，可用环境变量覆盖。
