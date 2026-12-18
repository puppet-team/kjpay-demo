#!/usr/bin/env python3
"""信封调试：seal / open / raw。"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from kjpay_demo.config import DemoConfig
from kjpay_demo.crypto.envelope import EnvelopeCrypto
from kjpay_demo.transport.gateway_client import GatewayClient


def _read_payload(arg: str) -> str:
    p = Path(arg)
    return p.read_text(encoding="utf-8") if p.is_file() else arg


def main() -> None:
    if len(sys.argv) < 3:
        print(
            "用法: envelope_tool.py <seal|open|raw> <业务JSON|信封JSON或文件|path> [业务JSON]",
            file=sys.stderr,
        )
        sys.exit(2)
    cmd = sys.argv[1]
    config = DemoConfig.load()
    crypto = config.new_crypto()

    if cmd == "seal":
        print(EnvelopeCrypto.to_json(crypto.seal(_read_payload(sys.argv[2]))))
    elif cmd == "open":
        print(crypto.open_response(_read_payload(sys.argv[2])))
    elif cmd == "raw":
        if len(sys.argv) < 4:
            print("用法: envelope_tool.py raw <path> '<业务JSON>'", file=sys.stderr)
            sys.exit(2)
        gw = GatewayClient(config, crypto)
        try:
            print(gw.call(sys.argv[2], _read_payload(sys.argv[3])))
        finally:
            gw.close()
    else:
        print(f"未知命令: {cmd}", file=sys.stderr)
        sys.exit(2)


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"执行失败: {exc}", file=sys.stderr)
        sys.exit(1)