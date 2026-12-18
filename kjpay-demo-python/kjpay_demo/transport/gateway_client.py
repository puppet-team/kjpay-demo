"""网关 HTTP 通信：业务明文 ↔ 信封。"""

from __future__ import annotations

from typing import TYPE_CHECKING, Union

import httpx

from kjpay_demo.crypto.envelope import EnvelopeCrypto
from kjpay_demo.param.json_param import JsonParam

if TYPE_CHECKING:
    from kjpay_demo.config import DemoConfig


class GatewayClient:
    def __init__(self, config: "DemoConfig", crypto: EnvelopeCrypto) -> None:
        self._base_url = config.gateway_url()
        self._crypto = crypto
        timeout = httpx.Timeout(
            config.read_timeout_ms() / 1000.0,
            connect=config.connect_timeout_ms() / 1000.0,
        )
        self._client = httpx.Client(timeout=timeout, follow_redirects=False)

    def call(self, path: str, param: Union[JsonParam, str]) -> str:
        plain = param.plain_json() if isinstance(param, JsonParam) else param
        return self._call_plain(path, plain)

    def _call_plain(self, path: str, plain_json: str) -> str:
        body = EnvelopeCrypto.to_json(self._crypto.seal(plain_json))
        url = self._base_url + path
        print(f"--> POST {url}")
        print(f"    信封: {_abbreviate(body)}")

        response = self._client.post(
            url,
            content=body.encode("utf-8"),
            headers={"Content-Type": "application/json"},
        )
        print(f"<-- HTTP {response.status_code}")
        if response.status_code != 200:
            return response.text
        return self._crypto.open_response(response.text)

    @property
    def base_url(self) -> str:
        return self._base_url

    def close(self) -> None:
        self._client.close()


def _abbreviate(text: str, limit: int = 400) -> str:
    if len(text) <= limit:
        return text
    return f"{text[:limit]}...({len(text)} chars)"