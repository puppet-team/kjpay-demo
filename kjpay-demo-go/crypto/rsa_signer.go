package crypto

import (
	"crypto"
	"crypto/rand"
	"crypto/rsa"
	"crypto/sha256"
	"encoding/base64"
	"encoding/json"
	"fmt"
	"sort"
	"strings"
)

const SignType = "RSA2"

// Canonical builds the signature string: non-empty fields except sign, keys sorted ASCII.
func Canonical(fields map[string]interface{}) string {
	keys := make([]string, 0, len(fields))
	for k := range fields {
		if k == "sign" {
			continue
		}
		keys = append(keys, k)
	}
	sort.Strings(keys)
	var parts []string
	for _, k := range keys {
		v := fields[k]
		if v == nil {
			continue
		}
		s := canonicalValue(v)
		if s == "" {
			continue
		}
		parts = append(parts, k+"="+s)
	}
	return strings.Join(parts, "&")
}

func canonicalValue(v interface{}) string {
	switch x := v.(type) {
	case string:
		return x
	case []byte:
		return string(x)
	case int:
		return fmt.Sprintf("%d", x)
	case int32:
		return fmt.Sprintf("%d", x)
	case int64:
		return fmt.Sprintf("%d", x)
	case float64:
		if x == float64(int64(x)) {
			return fmt.Sprintf("%d", int64(x))
		}
		return fmt.Sprintf("%v", x)
	case float32:
		if x == float32(int64(x)) {
			return fmt.Sprintf("%d", int64(x))
		}
		return fmt.Sprintf("%v", x)
	case bool:
		return fmt.Sprintf("%t", x)
	case json.Number:
		return x.String()
	default:
		return fmt.Sprintf("%v", v)
	}
}

// Sign RSA2 (SHA256withRSA) over UTF-8 content, Base64 signature.
func Sign(privateKey *rsa.PrivateKey, content string) (string, error) {
	hash := sha256.Sum256([]byte(content))
	sig, err := rsa.SignPKCS1v15(rand.Reader, privateKey, crypto.SHA256, hash[:])
	if err != nil {
		return "", err
	}
	return base64.StdEncoding.EncodeToString(sig), nil
}

// Verify RSA2 signature.
func Verify(publicKey *rsa.PublicKey, content, signBase64 string) (bool, error) {
	sig, err := base64.StdEncoding.DecodeString(signBase64)
	if err != nil {
		return false, err
	}
	hash := sha256.Sum256([]byte(content))
	err = rsa.VerifyPKCS1v15(publicKey, crypto.SHA256, hash[:], sig)
	if err != nil {
		return false, nil
	}
	return true, nil
}