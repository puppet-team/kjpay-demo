"""联调配置：环境变量 > 配置文件 > 内置默认。"""

from __future__ import annotations

import os
from pathlib import Path
from typing import Optional

from kjpay_demo.crypto.envelope import EnvelopeCrypto
from kjpay_demo.crypto.pem_keys import read_private_key, read_public_key

DEFAULT_CONFIG_FILE = "kjpay-demo.properties"
_CONFIG_FILE_ENV = "KJPAY_DEMO_CONFIG"


class DemoConfig:
    def __init__(self, values: dict[str, str]) -> None:
        self._values = values

    @classmethod
    def load(cls, location: Optional[str] = None) -> "DemoConfig":
        if location is None:
            location = os.environ.get(_CONFIG_FILE_ENV) or DEFAULT_CONFIG_FILE
        props: dict[str, str] = {}
        text = cls._read_config_text(location)
        if text:
            for line in text.splitlines():
                line = line.strip()
                if not line or line.startswith("#"):
                    continue
                if "=" not in line:
                    continue
                key, _, val = line.partition("=")
                props[key.strip()] = val.strip()
        return cls(props)

    @staticmethod
    def _read_config_text(location: str) -> str:
        path = Path(location)
        if path.is_file():
            return path.read_text(encoding="utf-8")
        resource = Path(__file__).resolve().parent / "resources" / location
        if resource.is_file():
            return resource.read_text(encoding="utf-8")
        if location == DEFAULT_CONFIG_FILE:
            return ""
        raise FileNotFoundError(f"未找到配置文件: {location}")

    def gateway_url(self) -> str:
        url = self._value("kjpay.gateway.url", "http://127.0.0.1:9000", "KJPAY_GATEWAY_URL")
        return url.rstrip("/")

    def merchant_no(self) -> str:
        return self._value("kjpay.merchant.no", "M20240001", "KJPAY_MERCHANT_NO")

    def key_version(self) -> str:
        return self._value("kjpay.merchant.key-version", "1", "KJPAY_KEY_VERSION")

    def platform_public_key_pem(self) -> str:
        return self._value(
            "kjpay.cert.platform-public-key",
            "cert/platform-rsa-public.pem",
            "KJPAY_PLATFORM_PUBLIC_PEM",
        )

    def merchant_private_key_pem(self) -> str:
        return self._value(
            "kjpay.cert.merchant-private-key",
            "cert/merchant-rsa-private.pem",
            "KJPAY_MERCHANT_PRIVATE_PEM",
        )

    def notify_secret(self) -> str:
        return self._value("kjpay.merchant.notify-secret", "", "KJPAY_NOTIFY_SECRET")

    def connect_timeout_ms(self) -> int:
        return int(self._value("kjpay.http.connect-timeout-ms", "10000", None))

    def read_timeout_ms(self) -> int:
        return int(self._value("kjpay.http.read-timeout-ms", "30000", None))

    def new_crypto(self) -> EnvelopeCrypto:
        return EnvelopeCrypto(
            read_public_key(self.platform_public_key_pem()),
            read_private_key(self.merchant_private_key_pem()),
            self.merchant_no(),
            self.key_version(),
        )

    def _value(self, key: str, fallback: str, env_name: Optional[str]) -> str:
        if env_name:
            env = os.environ.get(env_name)
            if env is not None and env.strip():
                return env.strip()
        configured = self._values.get(key)
        if configured is None or not configured.strip():
            return fallback
        return configured.strip()