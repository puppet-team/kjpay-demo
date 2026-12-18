#!/usr/bin/env python3
"""OpenAPI 账户查询示例。"""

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
        print(OpenApiClient(gw).accounts_query())
    finally:
        gw.close()


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"OpenAPI 账户查询失败: {exc}", file=sys.stderr)
        sys.exit(1)