#!/usr/bin/env python3
"""收款人详情。"""

from _demo import gateway, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    with gateway(config) as gw:
        return OpenApiClient(gw).beneficiaries_query_by_sid(args[0])


if __name__ == "__main__":
    run(send, "<sid>", 1, 1)
