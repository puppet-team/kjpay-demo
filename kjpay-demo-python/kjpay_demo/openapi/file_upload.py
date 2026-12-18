"""OpenAPI 文件上传：multipart + 头签名。"""

from __future__ import annotations

import time
import uuid
from pathlib import Path

import httpx

from kjpay_demo.config import DemoConfig
from kjpay_demo.crypto.pem_keys import read_private_key
from kjpay_demo.crypto import rsa_signer
from kjpay_demo.openapi.paths import OpenApiPaths


class OpenApiFileUploadApi:
    def __init__(self, config: DemoConfig) -> None:
        self._config = config
        self._merchant_private = read_private_key(config.merchant_private_key_pem())
        timeout = httpx.Timeout(
            config.read_timeout_ms() / 1000.0,
            connect=config.connect_timeout_ms() / 1000.0,
        )
        self._client = httpx.Client(timeout=timeout, follow_redirects=False)

    def upload(self, file_path: Path | str) -> str:
        path = Path(file_path)
        if not path.is_file():
            raise FileNotFoundError(f"文件不存在: {path}")

        api_path = OpenApiPaths.FILES_UPLOAD
        timestamp = str(int(time.time() * 1000))
        nonce = uuid.uuid4().hex
        sign_fields = {
            "merchantNo": self._config.merchant_no(),
            "nonce": nonce,
            "path": api_path,
            "timestamp": timestamp,
        }
        sign = rsa_signer.sign(
            self._merchant_private, rsa_signer.canonical(sign_fields)
        )

        boundary = f"----kjpay{time.time_ns():x}"
        file_bytes = path.read_bytes()
        body = _build_multipart(boundary, path.name, file_bytes)
        url = self._config.gateway_url() + api_path

        print(f"--> POST {url} file={path.name}")
        response = self._client.post(
            url,
            content=body,
            headers={
                "Content-Type": f"multipart/form-data; boundary={boundary}",
                "X-Kjpay-Merchant-No": self._config.merchant_no(),
                "X-Kjpay-Timestamp": timestamp,
                "X-Kjpay-Nonce": nonce,
                "X-Kjpay-Sign": sign,
            },
        )
        print(f"<-- HTTP {response.status_code}")
        return response.text

    def close(self) -> None:
        self._client.close()


def _build_multipart(boundary: str, filename: str, file_bytes: bytes) -> bytes:
    preamble = (
        f"--{boundary}\r\n"
        f'Content-Disposition: form-data; name="file"; filename="{filename}"\r\n'
        "Content-Type: application/octet-stream\r\n\r\n"
    ).encode("utf-8")
    epilogue = f"\r\n--{boundary}--\r\n".encode("utf-8")
    return preamble + file_bytes + epilogue