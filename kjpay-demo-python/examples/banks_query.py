#!/usr/bin/env python3
"""银行查询。"""

from _demo import gateway, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    with gateway(config) as gw:
        return OpenApiClient(gw).banks_query(*args)


if __name__ == "__main__":
    run(send, "<individual|company> <currency>", 2, 2)
