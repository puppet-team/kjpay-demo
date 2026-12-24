package notify

import (
	"crypto/hmac"
	"crypto/sha256"
	"crypto/subtle"
	"encoding/hex"
	"strings"
)

const (
	HeaderTimestamp  = "X-Kjpay-Notify-Timestamp"
	HeaderSign       = "X-Kjpay-Notify-Sign"
	HeaderMerchantNo = "X-Kjpay-Merchant-No"
	HeaderBizType    = "X-Kjpay-Notify-Biz-Type"
	HeaderBizKey     = "X-Kjpay-Notify-Biz-Key"
)

// Verify checks payout notification HMAC-SHA256 sign (hex).
func Verify(notifySecret, timestamp, body, signHex string) bool {
	if notifySecret == "" || timestamp == "" || body == "" || signHex == "" {
		return false
	}
	expected, err := HMACSha256Hex(notifySecret, timestamp+"\n"+body)
	if err != nil {
		return false
	}
	return subtle.ConstantTimeCompare([]byte(expected), []byte(strings.TrimSpace(strings.ToLower(signHex)))) == 1
}

// HMACSha256Hex returns lowercase hex HMAC-SHA256.
func HMACSha256Hex(secret, content string) (string, error) {
	mac := hmac.New(sha256.New, []byte(secret))
	if _, err := mac.Write([]byte(content)); err != nil {
		return "", err
	}
	return hex.EncodeToString(mac.Sum(nil)), nil
}