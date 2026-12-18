#!/usr/bin/env python3
"""本地校验出款通知 HMAC 签名（不发起 HTTP）。"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from kjpay_demo.notify.hmac_verifier import NotifyHmacVerifier


def main() -> None:
    if len(sys.argv) < 5:
        print(
            "用法: notify_verify.py <notifySecret> <timestamp> <bodyJson> <signHex>",
            file=sys.stderr,
        )
        sys.exit(2)
    ok = NotifyHmacVerifier.verify(sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4])
    print("验签通过" if ok else "验签失败")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()