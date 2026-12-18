package crypto

import (
	"bytes"
	"crypto/rsa"
	"encoding/base64"
	"encoding/json"
	"errors"
	"time"
)

const (
	ProtocolVersion = "1.0"
	EncryptType     = "AES"
)

// EnvelopeCrypto seals and opens RSA2+AES JSON envelopes.
type EnvelopeCrypto struct {
	PlatformPublic *rsa.PublicKey
	MerchantPrivate *rsa.PrivateKey
	MerchantNo      string
	KeyVersion      string
}

// NewEnvelopeCrypto constructs a merchant-side envelope helper.
func NewEnvelopeCrypto(platformPublic *rsa.PublicKey, merchantPrivate *rsa.PrivateKey, merchantNo, keyVersion string) *EnvelopeCrypto {
	return &EnvelopeCrypto{
		PlatformPublic:  platformPublic,
		MerchantPrivate: merchantPrivate,
		MerchantNo:      merchantNo,
		KeyVersion:      keyVersion,
	}
}

// Seal turns business plaintext JSON into a signed envelope map.
func (e *EnvelopeCrypto) Seal(plainJSON string) (map[string]interface{}, error) {
	contentKey, err := NewContentKey()
	if err != nil {
		return nil, err
	}
	wrappedKey, err := WrapKey(contentKey, e.PlatformPublic)
	if err != nil {
		return nil, err
	}
	data, err := Encrypt(contentKey, []byte(plainJSON))
	if err != nil {
		return nil, err
	}
	nonce, err := NonceHex()
	if err != nil {
		return nil, err
	}
	envelope := map[string]interface{}{
		"merchantNo":  e.MerchantNo,
		"version":     ProtocolVersion,
		"encryptType": EncryptType,
		"signType":    SignType,
		"keyVersion":  e.KeyVersion,
		"timestamp":   time.Now().UnixMilli(),
		"nonce":       nonce,
		"data":        base64.StdEncoding.EncodeToString(data),
		"key":         base64.StdEncoding.EncodeToString(wrappedKey),
	}
	sign, err := Sign(e.MerchantPrivate, Canonical(envelope))
	if err != nil {
		return nil, err
	}
	envelope["sign"] = sign
	return envelope, nil
}

// OpenResponse verifies and decrypts a gateway response body.
// Non-envelope gateway errors are returned unchanged.
func (e *EnvelopeCrypto) OpenResponse(responseBody string) (string, error) {
	var resp map[string]interface{}
	dec := json.NewDecoder(bytes.NewReader([]byte(responseBody)))
	dec.UseNumber()
	if err := dec.Decode(&resp); err != nil {
		return responseBody, nil
	}
	data, _ := resp["data"].(string)
	key, _ := resp["key"].(string)
	sign, _ := resp["sign"].(string)
	if data == "" || key == "" || sign == "" {
		return responseBody, nil
	}
	ok, err := Verify(e.PlatformPublic, Canonical(resp), sign)
	if err != nil {
		return "", err
	}
	if !ok {
		return "", errors.New("响应验签失败")
	}
	keyBytes, err := base64.StdEncoding.DecodeString(key)
	if err != nil {
		return "", err
	}
	contentKey, err := UnwrapKey(keyBytes, e.MerchantPrivate)
	if err != nil {
		return "", err
	}
	dataBytes, err := base64.StdEncoding.DecodeString(data)
	if err != nil {
		return "", err
	}
	plain, err := Decrypt(contentKey, dataBytes)
	if err != nil {
		return "", err
	}
	return PrettyJSON(string(plain))
}

// ToJSON marshals a value to compact JSON.
func ToJSON(value interface{}) (string, error) {
	b, err := json.Marshal(value)
	if err != nil {
		return "", err
	}
	return string(b), nil
}

// PrettyJSON returns indented JSON if the input is valid JSON.
func PrettyJSON(jsonStr string) (string, error) {
	var v interface{}
	dec := json.NewDecoder(bytes.NewReader([]byte(jsonStr)))
	dec.UseNumber()
	if err := dec.Decode(&v); err != nil {
		return jsonStr, nil
	}
	var buf bytes.Buffer
	enc := json.NewEncoder(&buf)
	enc.SetEscapeHTML(false)
	enc.SetIndent("", "  ")
	if err := enc.Encode(v); err != nil {
		return "", err
	}
	out := buf.Bytes()
	if len(out) > 0 && out[len(out)-1] == '\n' {
		out = out[:len(out)-1]
	}
	return string(out), nil
}

// CompactPlainJSON drops null and empty string fields from a map.
func CompactPlainJSON(fields map[string]interface{}) (string, error) {
	compact := make(map[string]interface{}, len(fields))
	for name, value := range fields {
		if value == nil {
			continue
		}
		if s, ok := value.(string); ok && s == "" {
			continue
		}
		compact[name] = value
	}
	return ToJSON(compact)
}