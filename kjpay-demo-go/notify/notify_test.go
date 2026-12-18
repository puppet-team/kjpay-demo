package notify

import "testing"

func TestNotifyHMACRoundTrip(t *testing.T) {
	secret := "test-notify-secret"
	ts := "1735286400000"
	body := `{"orderNo":"P1","status":"COMPLETED"}`
	sign, err := HMACSha256Hex(secret, ts+"\n"+body)
	if err != nil {
		t.Fatal(err)
	}
	if !Verify(secret, ts, body, sign) {
		t.Fatal("verify failed")
	}
}