#!/usr/bin/env python3
"""OpenAPI 出款查询示例。"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main() -> None:
    if len(sys.argv) < 2:
        print("用法: payout_query.py <orderNo> [sync=true|false]", file=sys.stderr)
        sys.exit(2)
    order_no = sys.argv[1]
    sync = len(sys.argv) > 2 and sys.argv[2].lower() in ("1", "true", "yes")

    config = DemoConfig.load()
    gw = GatewayClient(config, config.new_crypto())
    try:
        print(OpenApiClient(gw).payouts_query_by_order_no(order_no, sync))
    finally:
        gw.close()


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"出款查询失败: {exc}", file=sys.stderr)
        sys.exit(1)