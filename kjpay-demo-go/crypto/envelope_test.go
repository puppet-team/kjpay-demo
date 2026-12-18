package crypto

import (
	"crypto/rand"
	"crypto/rsa"
	"encoding/base64"
	"encoding/json"
	"strings"
	"testing"
)

func generateRSA(t *testing.T) *rsa.PrivateKey {
	t.Helper()
	key, err := rsa.GenerateKey(rand.Reader, 2048)
	if err != nil {
		t.Fatal(err)
	}
	return key
}

func TestRequestEnvelopeVerifiesAndDecryptsOnGatewaySide(t *testing.T) {
	platform := generateRSA(t)
	merchant := generateRSA(t)
	crypto := NewEnvelopeCrypto(&platform.PublicKey, merchant, "M20240001", "1")

	plain := `{"merchantOrderNo":"M20261210001","amount":20000,"mode":"CHECKOUT"}`
	envelope, err := crypto.Seal(plain)
	if err != nil {
		t.Fatal(err)
	}
	if envelope["merchantNo"] != "M20240001" {
		t.Fatalf("merchantNo: %v", envelope["merchantNo"])
	}
	if envelope["encryptType"] != "AES" || envelope["signType"] != "RSA2" {
		t.Fatalf("types: %v %v", envelope["encryptType"], envelope["signType"])
	}
	nonce, _ := envelope["nonce"].(string)
	if len(nonce) != 32 {
		t.Fatalf("nonce len %d", len(nonce))
	}
	ok, err := Verify(&merchant.PublicKey, Canonical(envelope), envelope["sign"].(string))
	if err != nil || !ok {
		t.Fatal("merchant signature should verify")
	}
	keyBytes, err := base64.StdEncoding.DecodeString(envelope["key"].(string))
	if err != nil {
		t.Fatal(err)
	}
	contentKey, err := UnwrapKey(keyBytes, platform)
	if err != nil {
		t.Fatal(err)
	}
	dataBytes, err := base64.StdEncoding.DecodeString(envelope["data"].(string))
	if err != nil {
		t.Fatal(err)
	}
	plainBytes, err := Decrypt(contentKey, dataBytes)
	if err != nil {
		t.Fatal(err)
	}
	if string(plainBytes) != plain {
		t.Fatalf("got %q", plainBytes)
	}
}

func TestResponseEnvelopeOpensOnMerchantSide(t *testing.T) {
	platform := generateRSA(t)
	merchant := generateRSA(t)
	crypto := NewEnvelopeCrypto(&platform.PublicKey, merchant, "M20240001", "1")

	bizJSON := `{"code":200,"message":"success","data":{"status":"PROCESSING"}}`
	contentKey, err := NewContentKey()
	if err != nil {
		t.Fatal(err)
	}
	dataEnc, err := Encrypt(contentKey, []byte(bizJSON))
	if err != nil {
		t.Fatal(err)
	}
	wrapped, err := WrapKey(contentKey, &merchant.PublicKey)
	if err != nil {
		t.Fatal(err)
	}
	resp := map[string]interface{}{
		"code":        "0000",
		"merchantNo":  "M20240001",
		"version":     ProtocolVersion,
		"encryptType": EncryptType,
		"signType":    SignType,
		"keyVersion":  "1",
		"timestamp":   int64(1735286400000),
		"nonce":       "0123456789abcdef0123456789abcdef",
		"data":        base64.StdEncoding.EncodeToString(dataEnc),
		"key":         base64.StdEncoding.EncodeToString(wrapped),
	}
	sign, err := Sign(platform, Canonical(resp))
	if err != nil {
		t.Fatal(err)
	}
	resp["sign"] = sign
	body, err := ToJSON(resp)
	if err != nil {
		t.Fatal(err)
	}
	opened, err := crypto.OpenResponse(body)
	if err != nil {
		t.Fatal(err)
	}
	if !strings.Contains(opened, "PROCESSING") {
		t.Fatalf("missing status: %s", opened)
	}
	if !strings.Contains(opened, "\n") {
		t.Fatal("expected pretty JSON")
	}
	var a, b interface{}
	if err := json.Unmarshal([]byte(bizJSON), &a); err != nil {
		t.Fatal(err)
	}
	if err := json.Unmarshal([]byte(opened), &b); err != nil {
		t.Fatal(err)
	}
	aj, _ := json.Marshal(a)
	bj, _ := json.Marshal(b)
	if string(aj) != string(bj) {
		t.Fatalf("json mismatch:\n%s\n%s", aj, bj)
	}
}

func TestCanonicalSortsAsciiAndSkipsBlankFields(t *testing.T) {
	fields := map[string]interface{}{
		"timestamp":  int64(1735286400000),
		"merchantNo": "M20240001",
		"nonce":      "abc",
		"keyVersion": "",
		"sign":       "should-be-ignored",
	}
	got := Canonical(fields)
	want := "merchantNo=M20240001&nonce=abc&timestamp=1735286400000"
	if got != want {
		t.Fatalf("got %q want %q", got, want)
	}
}

func TestSignatureMatchesKeyPairOnly(t *testing.T) {
	platform := generateRSA(t)
	merchant := generateRSA(t)
	content := "merchantNo=M20240001&nonce=abc"
	sign, err := Sign(merchant, content)
	if err != nil {
		t.Fatal(err)
	}
	ok, err := Verify(&merchant.PublicKey, content, sign)
	if err != nil || !ok {
		t.Fatal("expected verify ok")
	}
	ok, err = Verify(&platform.PublicKey, content, sign)
	if err != nil {
		t.Fatal(err)
	}
	if ok {
		t.Fatal("wrong public key should fail")
	}
}

func TestPlainGatewayErrorBodyPassesThrough(t *testing.T) {
	platform := generateRSA(t)
	merchant := generateRSA(t)
	crypto := NewEnvelopeCrypto(&platform.PublicKey, merchant, "M20240001", "1")
	body := `{"code":"4001","message":"商户号不存在"}`
	out, err := crypto.OpenResponse(body)
	if err != nil {
		t.Fatal(err)
	}
	if out != body {
		t.Fatalf("got %q", out)
	}
}