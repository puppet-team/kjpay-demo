"""Exercise the merchant demos against an ephemeral loopback gateway."""

import json
import os
import subprocess
import sys
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from threading import Thread

import pytest
from cryptography.hazmat.primitives import serialization as pem
from cryptography.hazmat.primitives.asymmetric import rsa

from kjpay_demo.crypto import rsa_signer
from kjpay_demo.crypto.envelope import EnvelopeCrypto

LANGS = os.getenv("DEMO_LANGS", "python").split(",")
ROOT = Path(__file__).resolve().parents[1]
JAVA_JAR = ROOT / "kjpay-demo-java/target/kjpay-demo-java.jar"
PROFILE = ROOT / "docs/beneficiary.example.json"
PERSON = json.loads(PROFILE.read_text(encoding="utf-8"))
BANK = {"beneficiaryEntityType": "company", "currency": "USD"}
DETAILS = dict(BANK, beneficiaryCountry="US", bankCountry="US")
QUOTE = dict(beneficiaryId="B1", amount="12.34", buyCurrency="USD", fxMode="DESTINATION_AMOUNT")
CREATE = dict(QUOTE, reason="COMPUTER_SERVICES", chargeType="ours", bankAccountNumber="0012345678",
              idempotencyKey="demo-test", tradePic="proof.pdf", feeAccountId="A1")
CASES = [
    ("accounts_query", [], "accounts/query", {}),
    ("banks_query", ["company", "USD"], "banks/query", BANK),
    ("beneficiary_required_details", ["company", "USD", "US", "US"],
     "beneficiaries/required-details", DETAILS),
    ("beneficiary_required_details", ["company", "USD", "US", "US", "bank1"],
     "beneficiaries/required-details", dict(DETAILS, bankId="bank1")),
    ("beneficiary_create", [PROFILE], "beneficiaries", PERSON),
    ("beneficiary_query", ["B1"], "beneficiaries/query", {"sid": "B1"}),
    ("beneficiary_list", [], "beneficiaries/query", {"page": 0, "size": 10}),
    ("beneficiary_list", ["2", "25", "1"], "beneficiaries/query",
     {"page": 2, "size": 25, "beneficiaryType": 1}),
    ("beneficiary_update", ["B1", PROFILE], "beneficiaries/update", {"sid": "B1", "profile": PERSON}),
    ("payout_quote", ["B1", "12.34", "USD"], "payouts/quote", QUOTE),
    ("payout_create", ["B1", "0012345678", "12.34", "USD"], "payouts", CREATE),
    ("payout_query", ["P1", "false"], "payouts/query", {"orderNo": "P1", "sync": False}),
    ("payout_list", ["1", "15", "COMPLETED"], "payouts/query",
     {"page": 1, "size": 15, "status": "COMPLETED"}),
    ("file_upload", [], "files/upload", None),
]


# Java 示例直接使用源码中的业务参数，每个入口只运行一次，不传入 main 参数。
JAVA_CASES = [
    ("accounts_query", [], "accounts/query", {}),
    ("banks_query", [], "banks/query", BANK),
    ("beneficiary_required_details", [], "beneficiaries/required-details", DETAILS),
    ("beneficiary_create", [], "beneficiaries", PERSON),
    ("beneficiary_query", [], "beneficiaries/query", {"sid": "B1"}),
    ("beneficiary_list", [], "beneficiaries/query", {"page": 0, "size": 10, "beneficiaryType": 1}),
    ("beneficiary_update", [], "beneficiaries/update",
     {"sid": "B1", "profile": dict(PERSON, expectedMonthlyActivityVolume=20)}),
    ("payout_quote", [], "payouts/quote", QUOTE),
    ("payout_create", [], "payouts", dict(QUOTE, reason="COMPUTER_SERVICES", chargeType="ours",
                                          bankAccountNumber="0012345678", idempotencyKey="demo-test")),
    ("payout_query", [], "payouts/query", {"sync": True}),
    ("payout_list", [], "payouts/query", {"page": 0, "size": 10, "status": "COMPLETED"}),
    ("file_upload", [], "files/upload", None),
]


@pytest.fixture(scope="module")
def gateway(tmp_path_factory):
    tmp = tmp_path_factory.mktemp("openapi")
    merchant = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    platform = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    private, public = tmp / "merchant.pem", tmp / "platform.pem"
    private.write_bytes(merchant.private_bytes(pem.Encoding.PEM, pem.PrivateFormat.PKCS8, pem.NoEncryption()))
    public.write_bytes(platform.public_key().public_bytes(pem.Encoding.PEM, pem.PublicFormat.SubjectPublicKeyInfo))
    crypto = EnvelopeCrypto(merchant.public_key(), platform, "demo-test", "1")
    received = []

    class Handler(BaseHTTPRequestHandler):
        def do_POST(self):
            body = self.rfile.read(int(self.headers["Content-Length"]))
            received.append((self.path, self.headers, body))
            response = '{"code":200,"data":"demo-ok"}'
            if not self.path.endswith("/files/upload"):
                response = json.dumps(crypto.seal(response))
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(response.encode())

    with HTTPServer(("127.0.0.1", 0), Handler) as server:
        thread = Thread(target=server.serve_forever, daemon=True)
        thread.start()
        env = dict(os.environ, KJPAY_GATEWAY_URL=f"http://127.0.0.1:{server.server_port}",
                   KJPAY_MERCHANT_NO="demo-test", KJPAY_KEY_VERSION="1",
                   KJPAY_MERCHANT_PRIVATE_PEM=str(private), KJPAY_PLATFORM_PUBLIC_PEM=str(public),
                   KJPAY_IDEMPOTENCY_KEY="demo-test", KJPAY_TRADE_PIC="proof.pdf", KJPAY_FEE_ACCOUNT_ID="A1",
                   NO_PROXY="127.0.0.1", no_proxy="127.0.0.1")
        try:
            yield env, received, crypto, merchant.public_key()
        finally:
            server.shutdown()
            thread.join()


def command(lang, name):
    if lang == "java":
        main = "OpenApi" + "".join(part.title() for part in name.split("_")) + "Main"
        return ["java", "-cp", str(JAVA_JAR), "com.kjpay.demo.main.openapi." + main]
    if lang == "go":
        return ["go", "run", "./cmd/" + name]
    if lang == "php":
        return ["php", "examples/" + name + ".php"]
    if lang == "python":
        return [sys.executable, "examples/" + name + ".py"]
    raise ValueError(lang)


@pytest.mark.parametrize("lang,name,args,route,expected", [
    (lang, *case) for lang in LANGS for case in (JAVA_CASES if lang == "java" else CASES)
])
def test_example(lang, name, args, route, expected, gateway, tmp_path):
    env, received, crypto, public = gateway
    received.clear()
    if name == "file_upload":
        proof = tmp_path / "proof.pdf"
        proof.write_bytes(b"%PDF-demo\x00\xff")
        if lang != "java":
            args = [proof]
    # Java 上传示例读取工作目录下的 proof.pdf，测试仅访问临时文件。
    cwd = tmp_path if lang == "java" else ROOT / ("kjpay-demo-" + lang)
    result = subprocess.run([*command(lang, name), *args], cwd=cwd,
                            env=env, capture_output=True, text=True, timeout=60)
    assert result.returncode == 0, result.stderr
    assert "demo-ok" in result.stdout
    if name == "payout_create":
        assert "idempotencyKey=demo-test" in result.stderr
    (path, headers, body), = received
    assert path == "/api/rsa/openapi/v1/" + route
    if name == "file_upload":
        fields = dict(merchantNo=headers["X-Kjpay-Merchant-No"], path=path,
                      timestamp=headers["X-Kjpay-Timestamp"], nonce=headers["X-Kjpay-Nonce"])
        assert fields["merchantNo"] == "demo-test" and fields["timestamp"] and fields["nonce"]
        assert rsa_signer.verify(public, rsa_signer.canonical(fields), headers["X-Kjpay-Sign"])
        assert headers["Content-Type"].startswith("multipart/form-data; boundary=")
        assert b'name="file"; filename="proof.pdf"' in body and proof.read_bytes() in body
    else:
        assert json.loads(body)["merchantNo"] == "demo-test"
        actual = json.loads(crypto.open_response(body.decode()))
        if "amount" in actual:
            actual["amount"] = str(actual["amount"])
        if lang == "java" and name == "payout_query":
            # 允许开发者直接替换本地订单号，无需把订单号复制到测试中。
            assert actual.pop("orderNo").strip()
        assert actual == expected


INVALID_CLI_INPUT = [
    ("beneficiary_list", ["0", "10", "3"]),
    ("beneficiary_update", ["B1", "nested.json"]),
    ("payout_list", ["-1"]),
    ("file_upload", ["missing.pdf"]),
]


@pytest.mark.parametrize("lang,name,args", [
    (lang, *case) for lang in LANGS
    for case in ([("file_upload", [])] if lang == "java" else INVALID_CLI_INPUT)
])
def test_invalid_input_stops_before_http(lang, name, args, gateway, tmp_path):
    env, received, _, _ = gateway
    received.clear()
    (tmp_path / "nested.json").write_text('{"sid":"B1","profile":{}}', encoding="utf-8")
    args = [tmp_path / a if a.endswith((".json", ".pdf")) else a for a in args]
    cwd = tmp_path if lang == "java" else ROOT / ("kjpay-demo-" + lang)
    result = subprocess.run([*command(lang, name), *args], cwd=cwd,
                            env=env, capture_output=True, text=True, timeout=60)
    assert result.returncode != 0
    assert not received


@pytest.mark.skipif("java" not in LANGS, reason="仅运行 Java 示例时验证")
@pytest.mark.parametrize("main,paths", [
    ("IdnCollectMain", ["collect"]),
    ("IdnCollectQueryMain", ["collect/query"]),
    ("IdnCollectFlowMain", ["collect", "collect/query"]),
    ("IdnPayoutMain", ["payout"]),
    ("IdnPayoutQueryMain", ["payout/query"]),
    ("EnvelopeToolMain", []),
    ("openapi.OpenApiNotifyVerifyMain", []),
])
def test_java_main_without_arguments(main, paths, gateway, tmp_path):
    env, received, crypto, _ = gateway
    received.clear()
    result = subprocess.run(["java", "-cp", str(JAVA_JAR), "com.kjpay.demo.main." + main],
                            cwd=tmp_path, env=env, capture_output=True, text=True, timeout=60)
    assert result.returncode == 0, result.stderr
    assert [path for path, _, _ in received] == ["/api/rsa/idn/" + path for path in paths]
    if main == "EnvelopeToolMain":
        assert json.loads(crypto.open_response(result.stdout)) == {}
    elif main == "openapi.OpenApiNotifyVerifyMain":
        assert "验签通过" in result.stdout
    else:
        bodies = [json.loads(crypto.open_response(body.decode())) for _, _, body in received]
        assert bodies[0]["merchantOrderNo"]
        assert len({body["merchantOrderNo"] for body in bodies}) == 1
        if paths[0] == "collect":
            assert bodies[0]["amount"] == 20000 and bodies[0]["mode"] == "CHECKOUT"
        if paths[0] == "payout":
            assert bodies[0]["amount"] == 10000 and bodies[0]["bankCode"] == "BCA"
