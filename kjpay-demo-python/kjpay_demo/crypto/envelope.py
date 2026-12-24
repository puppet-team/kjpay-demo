"""信封组包 / 拆包门面。"""

from __future__ import annotations

import base64
import json
import os
import time
from typing import Any

from cryptography.hazmat.primitives.asymmetric import rsa

from kjpay_demo.crypto import aes_gcm, rsa_envelope, rsa_signer

PROTOCOL_VERSION = "1.0"
ENCRYPT_TYPE = "AES"
_NONCE_BYTES = 16


def _to_hex(data: bytes) -> str:
    return data.hex()


class EnvelopeCrypto:
    def __init__(
        self,
        platform_public_key: rsa.RSAPublicKey,
        merchant_private_key: rsa.RSAPrivateKey,
        merchant_no: str,
        key_version: str,
    ) -> None:
        self._platform_public = platform_public_key
        self._merchant_private = merchant_private_key
        self.merchant_no = merchant_no
        self.key_version = key_version

    def seal(self, plain_json: str) -> dict[str, Any]:
        content_key = aes_gcm.new_content_key()
        wrapped = rsa_envelope.wrap_key(content_key, self._platform_public)
        data = aes_gcm.encrypt(content_key, plain_json.encode("utf-8"))

        envelope: dict[str, Any] = {
            "merchantNo": self.merchant_no,
            "version": PROTOCOL_VERSION,
            "encryptType": ENCRYPT_TYPE,
            "signType": rsa_signer.SIGN_TYPE,
            "keyVersion": self.key_version,
            "timestamp": int(time.time() * 1000),
            "nonce": _to_hex(os.urandom(_NONCE_BYTES)),
            "data": base64.b64encode(data).decode("ascii"),
            "key": base64.b64encode(wrapped).decode("ascii"),
        }
        envelope["sign"] = rsa_signer.sign(
            self._merchant_private, rsa_signer.canonical(envelope)
        )
        return envelope

    def open_response(self, response_body: str) -> str:
        resp = json.loads(response_body)
        data = resp.get("data")
        key = resp.get("key")
        sign = resp.get("sign")
        if not (isinstance(data, str) and isinstance(key, str) and isinstance(sign, str)):
            return response_body
        if not rsa_signer.verify(
            self._platform_public, rsa_signer.canonical(resp), sign
        ):
            raise ValueError("响应验签失败")
        content_key = rsa_envelope.unwrap_key(
            base64.b64decode(key), self._merchant_private
        )
        plain = aes_gcm.decrypt(content_key, base64.b64decode(data))
        return pretty_json(plain.decode("utf-8"))

    @staticmethod
    def to_json(value: Any) -> str:
        return json.dumps(value, ensure_ascii=False, separators=(",", ":"))


def pretty_json(json_text: str) -> str:
    return json.dumps(json.loads(json_text), ensure_ascii=False, indent=2)