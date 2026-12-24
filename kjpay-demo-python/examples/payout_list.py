#!/usr/bin/env python3
"""出款分页查询。"""

from _demo import gateway, pagination, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    page, size = pagination(args)
    with gateway(config) as gw:
        return OpenApiClient(gw).payouts_query_page(args[2] if len(args) == 3 else None, page, size)


if __name__ == "__main__":
    run(send, "[page] [size] [status]", 0, 3)
