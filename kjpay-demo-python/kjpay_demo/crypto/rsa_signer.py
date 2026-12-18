"""RSA2（SHA256withRSA / PKCS1v15）签名与验签。"""

from __future__ import annotations

import base64
from typing import Any, Mapping

from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa

SIGN_TYPE = "RSA2"


def canonical(fields: Mapping[str, Any]) -> str:
    """除 sign 外非空字段按 key ASCII 升序拼接 k=v。"""
    parts: list[str] = []
    for key in sorted(fields.keys()):
        if key == "sign":
            continue
        value = fields[key]
        if value is None:
            continue
        text = str(value)
        if not text:
            continue
        parts.append(f"{key}={text}")
    return "&".join(parts)


def sign(private_key: rsa.RSAPrivateKey, content: str) -> str:
    sig = private_key.sign(
        content.encode("utf-8"),
        padding.PKCS1v15(),
        hashes.SHA256(),
    )
    return base64.b64encode(sig).decode("ascii")


def verify(public_key: rsa.RSAPublicKey, content: str, sign_b64: str) -> bool:
    try:
        public_key.verify(
            base64.b64decode(sign_b64),
            content.encode("utf-8"),
            padding.PKCS1v15(),
            hashes.SHA256(),
        )
        return True
    except Exception:
        return False