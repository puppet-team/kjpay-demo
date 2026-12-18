"""OpenAPI 路径与通知等离线用例。"""

from kjpay_demo.crypto.envelope import ENCRYPT_TYPE, PROTOCOL_VERSION
from kjpay_demo.crypto import rsa_signer
from kjpay_demo.notify.hmac_verifier import NotifyHmacVerifier
from kjpay_demo.openapi.paths import OpenApiPaths
from kjpay_demo.param.json_param import JsonParam


def test_openapi_paths_under_rsa_prefix():
    assert OpenApiPaths.PAYOUTS_CREATE.startswith("/api/rsa/openapi/v1/")
    assert OpenApiPaths.FILES_UPLOAD == "/api/rsa/openapi/v1/files/upload"


def test_json_param_drops_empty():
    m = {"amount": "100.00", "sellCurrency": "", "note": None}
    text = JsonParam.of(m).plain_json()
    assert "amount" in text
    assert "sellCurrency" not in text
    assert "note" not in text


def test_upload_sign_canonical_order():
    fields = {
        "timestamp": "1",
        "path": OpenApiPaths.FILES_UPLOAD,
        "merchantNo": "M1",
        "nonce": "n",
    }
    assert (
        rsa_signer.canonical(fields)
        == "merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1"
    )


def test_notify_hmac_round_trip():
    secret = "test-notify-secret"
    ts = "1735286400000"
    body = '{"orderNo":"P1","status":"COMPLETED"}'
    sign = NotifyHmacVerifier.hmac_sha256_hex(secret, f"{ts}\n{body}")
    assert NotifyHmacVerifier.verify(secret, ts, body, sign)


def test_protocol_constants():
    assert PROTOCOL_VERSION == "1.0"
    assert ENCRYPT_TYPE == "AES"
    assert rsa_signer.SIGN_TYPE == "RSA2"