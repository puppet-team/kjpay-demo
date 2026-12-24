#!/usr/bin/env python3
"""收付款人分页查询。"""

from _demo import gateway, pagination, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    page, size = pagination(args)
    with gateway(config) as gw:
        return OpenApiClient(gw).beneficiaries_query_page(page, size, *args[2:])


if __name__ == "__main__":
    run(send, "[page] [size] [1|2]", 0, 3)
