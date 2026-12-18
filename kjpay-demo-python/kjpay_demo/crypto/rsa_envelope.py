"""RSA 数字信封：RSA-OAEP(SHA-256, MGF1-SHA-256)。"""

from __future__ import annotations

from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.asymmetric import padding, rsa


_OAEP = padding.OAEP(
    mgf=padding.MGF1(algorithm=hashes.SHA256()),
    algorithm=hashes.SHA256(),
    label=None,
)


def wrap_key(content_key: bytes, public_key: rsa.RSAPublicKey) -> bytes:
    return public_key.encrypt(content_key, _OAEP)


def unwrap_key(wrapped_key: bytes, private_key: rsa.RSAPrivateKey) -> bytes:
    return private_key.decrypt(wrapped_key, _OAEP)