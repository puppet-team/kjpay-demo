"""加密模块离线用例（不依赖网关）。"""

from __future__ import annotations

import base64
import json

import pytest
from cryptography.hazmat.primitives.asymmetric import rsa
from cryptography.hazmat.primitives.asymmetric import padding as asym_padding

from kjpay_demo.crypto import aes_gcm, rsa_envelope, rsa_signer
from kjpay_demo.crypto.envelope import EnvelopeCrypto, pretty_json


@pytest.fixture(scope="module")
def keypairs() -> tuple[rsa.RSAPrivateKey, rsa.RSAPublicKey, rsa.RSAPrivateKey, rsa.RSAPublicKey]:
    platform_private = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    merchant_private = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    return (
        platform_private,
        platform_private.public_key(),
        merchant_private,
        merchant_private.public_key(),
    )


@pytest.fixture(scope="module")
def crypto(keypairs) -> EnvelopeCrypto:
    _, platform_public, merchant_private, _ = keypairs
    return EnvelopeCrypto(platform_public, merchant_private, "M20240001", "1")


def test_request_envelope_verifies_and_decrypts(keypairs, crypto):
    platform_private, _, _, merchant_public = keypairs
    plain = '{"merchantOrderNo":"M20261210001","amount":20000,"mode":"CHECKOUT"}'
    envelope = crypto.seal(plain)

    assert envelope["merchantNo"] == "M20240001"
    assert envelope["encryptType"] == "AES"
    assert envelope["signType"] == "RSA2"
    assert len(envelope["nonce"]) == 32

    assert rsa_signer.verify(
        merchant_public, rsa_signer.canonical(envelope), envelope["sign"]
    )

    content_key = rsa_envelope.unwrap_key(
        base64.b64decode(envelope["key"]), platform_private
    )
    plain_bytes = aes_gcm.decrypt(
        content_key, base64.b64decode(envelope["data"])
    )
    assert plain_bytes.decode("utf-8") == plain


def test_response_envelope_opens(crypto, keypairs):
    _, _, merchant_private, merchant_public = keypairs
    _, platform_public, _, _ = keypairs
    biz_json = '{"code":200,"message":"success","data":{"status":"PROCESSING"}}'

    content_key = aes_gcm.new_content_key()
    resp = {
        "code": "0000",
        "merchantNo": "M20240001",
        "version": EnvelopeCrypto.__init__.__doc__ and EnvelopeCrypto or EnvelopeCrypto,
    }
    # fix - use module constants
    from kjpay_demo.crypto.envelope import ENCRYPT_TYPE, PROTOCOL_VERSION

    resp = {
        "code": "0000",
        "merchantNo": "M20240001",
        "version": PROTOCOL_VERSION,
        "encryptType": ENCRYPT_TYPE,
        "signType": rsa_signer.SIGN_TYPE,
        "keyVersion": "1",
        "timestamp": 1735286400000,
        "nonce": "0123456789abcdef0123456789abcdef",
        "data": base64.b64encode(
            aes_gcm.encrypt(content_key, biz_json.encode("utf-8"))
        ).decode("ascii"),
        "key": base64.b64encode(
            rsa_envelope.wrap_key(content_key, merchant_public)
        ).decode("ascii"),
    }
    platform_private = keypairs[0]
    resp["sign"] = rsa_signer.sign(
        platform_private, rsa_signer.canonical(resp)
    )

    opened = crypto.open_response(json.dumps(resp))
    assert "PROCESSING" in opened
    assert "\n" in opened
    assert json.loads(biz_json) == json.loads(opened)


def test_tampered_response_fails(crypto):
    resp = crypto.seal('{"merchantOrderNo":"M1"}')
    resp["data"] = base64.b64encode(b"{}").decode("ascii")
    with pytest.raises(ValueError, match="验签"):
        crypto.open_response(json.dumps(resp))


def test_plain_gateway_error_passes_through(crypto):
    body = '{"code":"4001","message":"商户号不存在"}'
    assert crypto.open_response(body) == body


def test_canonical_sorts_ascii_and_skips_blank():
    fields = {
        "timestamp": 1735286400000,
        "merchantNo": "M20240001",
        "nonce": "abc",
        "keyVersion": "",
        "sign": "should-be-ignored",
    }
    assert (
        rsa_signer.canonical(fields)
        == "merchantNo=M20240001&nonce=abc&timestamp=1735286400000"
    )


def test_signature_matches_key_pair_only(keypairs):
    _, platform_public, merchant_private, merchant_public = keypairs
    content = "merchantNo=M20240001&nonce=abc"
    sign = rsa_signer.sign(merchant_private, content)
    assert rsa_signer.verify(merchant_public, content, sign)
    assert not rsa_signer.verify(platform_public, content, sign)