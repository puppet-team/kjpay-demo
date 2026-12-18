#!/usr/bin/env python3
"""Demo: OpenAPI 账户查询。"""

from __future__ import annotations

import sys

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main() -> int:
    try:
        config = DemoConfig.load()
        client = GatewayClient(config, config.new_crypto())
        print(OpenApiClient(client).accounts_query())
        client.close()
        return 0
    except Exception as exc:  # noqa: BLE001
        print(f"OpenAPI 账户查询失败: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
