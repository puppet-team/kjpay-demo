package openapi

import (
	"strings"
	"testing"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/notify"
)

func TestOpenAPIPathsUnderRsaPrefix(t *testing.T) {
	if !strings.HasPrefix(PayoutsCreate, "/api/rsa/openapi/v1/") {
		t.Fatal(PayoutsCreate)
	}
	if FilesUpload != "/api/rsa/openapi/v1/files/upload" {
		t.Fatal(FilesUpload)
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
		t.Fatalf("%s", json)
	}
}

func TestUploadSignCanonicalOrder(t *testing.T) {
	fields := map[string]interface{}{
		"timestamp":  "1",
		"path":       FilesUpload,
		"merchantNo": "M1",
		"nonce":      "n",
	}
	want := "merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1"
	if crypto.Canonical(fields) != want {
		t.Fatalf("got %q", crypto.Canonical(fields))
	}
}

func TestNotifyHMACRoundTripFromOpenAPI(t *testing.T) {
	secret := "test-notify-secret"
	ts := "1735286400000"
	body := `{"orderNo":"P1","status":"COMPLETED"}`
	sign, err := notify.HMACSha256Hex(secret, ts+"\n"+body)
	if err != nil {
		t.Fatal(err)
	}
	if !notify.Verify(secret, ts, body, sign) {
		t.Fatal("verify failed")
	}
}

func TestProtocolConstants(t *testing.T) {
	if crypto.ProtocolVersion != "1.0" || crypto.EncryptType != "AES" || crypto.SignType != "RSA2" {
		t.Fatal()
	}
}