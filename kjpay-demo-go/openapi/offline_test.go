package openapi_test

import (
	"strings"
	"testing"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/notify"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
)

func TestPathsUnderRsaPrefix(t *testing.T) {
	if !strings.HasPrefix(openapi.PayoutsCreate, "/api/rsa/openapi/v1/") {
		t.Fatalf("unexpected path: %s", openapi.PayoutsCreate)
	}
	if openapi.FilesUpload != "/api/rsa/openapi/v1/files/upload" {
		t.Fatalf("unexpected upload path: %s", openapi.FilesUpload)
	}
}

func TestUploadSignCanonicalOrder(t *testing.T) {
	fields := map[string]interface{}{
		"timestamp":  "1",
		"path":       openapi.FilesUpload,
		"merchantNo": "M1",
		"nonce":      "n",
	}
	got := crypto.Canonical(fields)
	want := "merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1"
	if got != want {
		t.Fatalf("canonical mismatch\n got=%s\nwant=%s", got, want)
	}
}

func TestNotifyHmacRoundTrip(t *testing.T) {
	secret := "test-notify-secret"
	ts := "1735286400000"
	body := `{"orderNo":"P1","status":"COMPLETED"}`
	sign, err := notify.HMACSha256Hex(secret, ts+"\n"+body)
	if err != nil {
		t.Fatal(err)
	}
	if !notify.Verify(secret, ts, body, sign) {
		t.Fatal("expected verify true")
	}
}

func TestProtocolConstants(t *testing.T) {
	if crypto.ProtocolVersion != "1.0" || crypto.EncryptType != "AES" || crypto.SignType != "RSA2" {
		t.Fatalf("protocol constants mismatch")
	}
}

func TestCompactPlainJSONDropsEmpty(t *testing.T) {
	json, err := crypto.CompactPlainJSON(map[string]interface{}{
		"amount":       "100.00",
		"sellCurrency": "",
		"note":         nil,
	})
	if err != nil {
		t.Fatal(err)
	}
	if !strings.Contains(json, "amount") || strings.Contains(json, "sellCurrency") || strings.Contains(json, "note") {
		t.Fatalf("unexpected compact json: %s", json)
	}
}
