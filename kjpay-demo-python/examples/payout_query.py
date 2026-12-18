#!/usr/bin/env python3
"""Demo: OpenAPI 出款查询。"""

from __future__ import annotations

import sys

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main(argv: list[str]) -> int:
    if len(argv) < 2:
        print("用法: payout_query.py <orderNo> [sync=true|false]", file=sys.stderr)
        return 2
    sync = True
    if len(argv) > 2:
        sync = argv[2].lower() in {"1", "true", "yes", "y"}
    try:
        config = DemoConfig.load()
        gw = GatewayClient(config, config.new_crypto())
        print(OpenApiClient(gw).payouts_query_by_order_no(argv[1], sync))
        gw.close()
        return 0
    except Exception as exc:  # noqa: BLE001
        print(f"OpenAPI 出款查询失败: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
