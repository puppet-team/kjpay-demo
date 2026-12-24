#!/usr/bin/env python3
"""收款人必填字段。"""

from _demo import gateway, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    with gateway(config) as gw:
        return OpenApiClient(gw).beneficiaries_required_details(*args)


if __name__ == "__main__":
    run(send, "<individual|company> <currency> <beneficiaryCountry> <bankCountry> [bankId]", 4, 5)
