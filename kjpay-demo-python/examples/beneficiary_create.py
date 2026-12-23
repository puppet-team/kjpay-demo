#!/usr/bin/env python3
"""创建收款人。"""

from _demo import gateway, profile, run
from kjpay_demo.openapi.client import OpenApiClient


def send(config, args):
    with gateway(config) as gw:
        return OpenApiClient(gw).beneficiaries_create(profile(args[0]))


if __name__ == "__main__":
    run(send, "<profile.json>", 1, 1)
