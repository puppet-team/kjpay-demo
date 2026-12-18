#!/usr/bin/env python3
"""Demo: 出款通知 HMAC 验签。"""

from __future__ import annotations

import sys

from kjpay_demo.config import DemoConfig
from kjpay_demo.notify.hmac_verifier import NotifyHmacVerifier


def main(argv: list[str]) -> int:
    if len(argv) < 3:
        print("用法: notify_verify.py <timestamp> <bodyJson> [signHex]", file=sys.stderr)
        return 2
    config = DemoConfig.load()
    secret = config.notify_secret()
    ts, body = argv[1], argv[2]
    if len(argv) > 3:
        sign = argv[3]
    else:
        sign = NotifyHmacVerifier.hmac_sha256_hex(secret, f"{ts}\n{body}")
        print(f"computedSign={sign}")
    ok = NotifyHmacVerifier.verify(secret, ts, body, sign)
    print(f"verify={ok}")
    return 0 if ok else 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
