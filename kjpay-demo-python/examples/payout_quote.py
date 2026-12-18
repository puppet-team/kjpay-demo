#!/usr/bin/env python3
"""OpenAPI 出款询价示例（请按实际业务修改请求体）。"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main() -> None:
    config = DemoConfig.load()
    gw = GatewayClient(config, config.new_crypto())
    try:
        quote_req = {
            "amount": "100.00",
            "sellCurrency": "USD",
            "buyCurrency": "IDR",
        }
        print(OpenApiClient(gw).payouts_quote(quote_req))
    finally:
        gw.close()


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"出款询价失败: {exc}", file=sys.stderr)
        sys.exit(1)