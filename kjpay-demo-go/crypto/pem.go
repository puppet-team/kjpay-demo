package crypto

import (
	"crypto/rsa"
	"crypto/x509"
	"encoding/base64"
	"fmt"
	"os"
	"strings"
)

const (
	publicHeader  = "-----BEGIN PUBLIC KEY-----"
	publicFooter  = "-----END PUBLIC KEY-----"
	privateHeader = "-----BEGIN PRIVATE KEY-----"
	privateFooter = "-----END PRIVATE KEY-----"
)

// LoadPublicKeyPEM reads PKIX RSA public key from a PEM file path.
func LoadPublicKeyPEM(location string) (*rsa.PublicKey, error) {
	text, err := readText(location)
	if err != nil {
		return nil, err
	}
	der, err := pemBytes(text, location, publicHeader, publicFooter)
	if err != nil {
		return nil, err
	}
	pub, err := x509.ParsePKIXPublicKey(der)
	if err != nil {
		return nil, err
	}
	rsaPub, ok := pub.(*rsa.PublicKey)
	if !ok {
		return nil, fmt.Errorf("非 RSA 公钥: %s", location)
	}
	return rsaPub, nil
}

// LoadPrivateKeyPEM reads PKCS#8 RSA private key from a PEM file path.
func LoadPrivateKeyPEM(location string) (*rsa.PrivateKey, error) {
	text, err := readText(location)
	if err != nil {
		return nil, err
	}
	der, err := pemBytes(text, location, privateHeader, privateFooter)
	if err != nil {
		return nil, err
	}
	key, err := x509.ParsePKCS8PrivateKey(der)
	if err != nil {
		return nil, err
	}
	rsaKey, ok := key.(*rsa.PrivateKey)
	if !ok {
		return nil, fmt.Errorf("非 RSA 私钥: %s", location)
	}
	return rsaKey, nil
}

func readText(location string) (string, error) {
	b, err := os.ReadFile(location)
	if err != nil {
		return "", fmt.Errorf("未找到密钥文件: %s — %w", location, err)
	}
	return string(b), nil
}

func pemBytes(text, location, header, footer string) ([]byte, error) {
	begin := strings.Index(text, header)
	end := strings.Index(text, footer)
	if begin < 0 || end < 0 {
		return nil, fmt.Errorf("PEM 格式不符，缺少 %s 标记: %s", header, location)
	}
	body := text[begin+len(header) : end]
	var stripped strings.Builder
	for _, r := range body {
		if r != ' ' && r != '\n' && r != '\r' && r != '\t' {
			stripped.WriteRune(r)
		}
	}
	return base64.StdEncoding.DecodeString(stripped.String())
}