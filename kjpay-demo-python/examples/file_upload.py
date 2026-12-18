#!/usr/bin/env python3
"""OpenAPI 文件上传示例。"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from kjpay_demo.config import DemoConfig
from kjpay_demo.openapi.file_upload import OpenApiFileUploadApi


def main() -> None:
    if len(sys.argv) < 2:
        print("用法: file_upload.py <文件路径>", file=sys.stderr)
        sys.exit(2)
    config = DemoConfig.load()
    api = OpenApiFileUploadApi(config)
    try:
        print(api.upload(Path(sys.argv[1])))
    finally:
        api.close()


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"文件上传失败: {exc}", file=sys.stderr)
        sys.exit(1)