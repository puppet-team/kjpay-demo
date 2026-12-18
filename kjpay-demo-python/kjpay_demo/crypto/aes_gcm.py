"""AES-256-GCM：密文格式 IV(12) ‖ ciphertext ‖ tag(16)。"""

from __future__ import annotations

import os

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

KEY_BYTES = 32
IV_LENGTH = 12


def new_content_key() -> bytes:
    return os.urandom(KEY_BYTES)


def encrypt(content_key: bytes, plain: bytes) -> bytes:
    iv = os.urandom(IV_LENGTH)
    cipher_with_tag = AESGCM(content_key).encrypt(iv, plain, None)
    return iv + cipher_with_tag


def decrypt(content_key: bytes, packed: bytes) -> bytes:
    if len(packed) <= IV_LENGTH:
        raise ValueError("data 长度非法，至少需要 IV + 16 字节 tag")
    iv = packed[:IV_LENGTH]
    cipher_with_tag = packed[IV_LENGTH:]
    return AESGCM(content_key).decrypt(iv, cipher_with_tag, None)