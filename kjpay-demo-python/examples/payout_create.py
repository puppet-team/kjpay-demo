#!/usr/bin/env python3
"""Demo: OpenAPI 出款下单。"""

from __future__ import annotations

import sys
import uuid

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.client import OpenApiClient
from kjpay_demo.transport.gateway_client import GatewayClient


def main(argv: list[str]) -> int:
    if len(argv) < 3:
        print(
            "用法: payout_create.py <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]",
            file=sys.stderr,
        )
        return 2
    amount = argv[3] if len(argv) > 3 else "100.00"
    buy_currency = argv[4] if len(argv) > 4 else "USD"
    try:
        config = DemoConfig.load()
        gw = GatewayClient(config, config.new_crypto())
        req = {
            "amount": amount,
            "buyCurrency": buy_currency,
            "beneficiaryId": argv[1],
            "bankAccountNumber": argv[2],
            "reason": "COMPUTER_SERVICES",
            "idempotencyKey": f"demo-{uuid.uuid4().hex}",
            "fxMode": "DESTINATION_AMOUNT",
            "chargeType": "ours",
        }
        print(OpenApiClient(gw).payouts_create(req))
        gw.close()
        return 0
    except Exception as exc:  # noqa: BLE001
        print(f"OpenAPI 出款下单失败: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
