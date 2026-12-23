"""OpenAPI 命令行示例共用的参数、配置和连接管理。"""

import json
import sys
from contextlib import closing
from pathlib import Path

from kjpay_demo.config import DemoConfig
from kjpay_demo.transport.gateway_client import GatewayClient


def profile(file: str) -> dict:
    data = json.loads(Path(file).read_text(encoding="utf-8"))
    if not isinstance(data, dict) or not data or "profile" in data or "sid" in data:
        raise ValueError("请提供完整的收款人 JSON 对象，不含 sid 或 profile 外层")
    return data


def pagination(args: list[str]) -> tuple[int, int]:
    page = int(args[0]) if args else 0
    size = int(args[1]) if len(args) > 1 else 10
    if page < 0 or not 1 <= size <= 100:
        raise ValueError("page 从 0 开始，size 应为 1 到 100")
    return page, size


def run(send, usage: str, minimum: int, maximum: int) -> None:
    args = sys.argv[1:]
    if not minimum <= len(args) <= maximum or not all(arg.strip() for arg in args):
        sys.exit(f"用法: {Path(sys.argv[0]).name} {usage}")
    try:
        print(send(DemoConfig.load(), args))
    except Exception as exc:
        sys.exit(f"OpenAPI 调用失败: {exc}")


def gateway(config: DemoConfig):
    return closing(GatewayClient(config, config.new_crypto()))
