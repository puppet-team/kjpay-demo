#!/usr/bin/env python3
"""Demo: OpenAPI 出款询价。"""

from __future__ import annotations

import sys

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main(argv: list[str]) -> int:
    if not 2 <= len(argv) <= 4:
        print(
            "用法: payout_quote.py <beneficiaryId> [amount] [buyCurrency]",
            file=sys.stderr,
        )
        return 2
    amount = argv[2] if len(argv) > 2 else "100.00"
    buy_currency = argv[3] if len(argv) > 3 else "USD"
    try:
        config = DemoConfig.load()
        gw = GatewayClient(config, config.new_crypto())
        req = {
            "amount": amount,
            "buyCurrency": buy_currency,
            "beneficiaryId": argv[1],
            "fxMode": "DESTINATION_AMOUNT",
        }
        print(OpenApiClient(gw).payouts_quote(req))
        gw.close()
        return 0
    except Exception as exc:  # noqa: BLE001
        print(f"OpenAPI 出款询价失败: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
