#!/usr/bin/env python3
"""上传交易证明。"""

from contextlib import closing

from _demo import run
from kjpay_demo.openapi.file_upload import OpenApiFileUploadApi


def send(config, args):
    with closing(OpenApiFileUploadApi(config)) as uploader:
        return uploader.upload(args[0])


if __name__ == "__main__":
    run(send, "<file>", 1, 1)
