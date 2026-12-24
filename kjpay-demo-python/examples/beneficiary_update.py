#!/usr/bin/env python3
"""更新收款人完整资料。"""

from _demo import gateway, profile, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    with gateway(config) as gw:
        return OpenApiClient(gw).beneficiaries_update(args[0], profile(args[1]))


if __name__ == "__main__":
    run(send, "<sid> <profile.json>", 2, 2)
