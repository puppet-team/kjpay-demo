"""PEM RSA 密钥装载（classpath 风格相对路径或绝对文件路径）。"""

from __future__ import annotations

import importlib.resources as pkg_resources
from pathlib import Path

from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import rsa

_PUBLIC_BEGIN = "-----BEGIN PUBLIC KEY-----"
_PUBLIC_END = "-----END PUBLIC KEY-----"
_PRIVATE_BEGIN = "-----BEGIN PRIVATE KEY-----"
_PRIVATE_END = "-----END PRIVATE KEY-----"


def _read_text(location: str) -> str:
    path = Path(location)
    if path.is_file():
        return path.read_text(encoding="utf-8")
    # kjpay_demo/resources/...
    resource_root = Path(__file__).resolve().parent.parent / "resources"
    candidate = resource_root / location
    if candidate.is_file():
        return candidate.read_text(encoding="utf-8")
    try:
        ref = pkg_resources.files("kjpay_demo").joinpath("resources", location)
        if ref.is_file():
            return ref.read_text(encoding="utf-8")
    except (ModuleNotFoundError, FileNotFoundError, TypeError):
        pass
    raise FileNotFoundError(f"未找到密钥文件（classpath 与文件系统均无）: {location}")


def _pem_der(text: str, location: str, header: str, footer: str) -> bytes:
    begin = text.find(header)
    end = text.find(footer)
    if begin < 0 or end < 0:
        raise ValueError(f"PEM 格式不符，缺少 {header} 标记: {location}")
    body = "".join(text[begin + len(header) : end].split())
    import base64

    return base64.b64decode(body)


def read_public_key(location: str) -> rsa.RSAPublicKey:
    text = _read_text(location)
    der = _pem_der(text, location, _PUBLIC_BEGIN, _PUBLIC_END)
    key = serialization.load_der_public_key(der)
    if not isinstance(key, rsa.RSAPublicKey):
        raise TypeError("期望 RSA 公钥")
    return key


def read_private_key(location: str) -> rsa.RSAPrivateKey:
    text = _read_text(location)
    der = _pem_der(text, location, _PRIVATE_BEGIN, _PRIVATE_END)
    key = serialization.load_der_private_key(der, password=None)
    if not isinstance(key, rsa.RSAPrivateKey):
        raise TypeError("期望 RSA 私钥")
    return key