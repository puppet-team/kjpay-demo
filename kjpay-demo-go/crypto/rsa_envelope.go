package crypto

import (
	"crypto/rand"
	"crypto/rsa"
	"crypto/sha256"
)

// WrapKey RSA-OAEP-SHA256 (MGF1-SHA256) encrypts the session key for the peer public key.
func WrapKey(contentKey []byte, to *rsa.PublicKey) ([]byte, error) {
	return rsa.EncryptOAEP(sha256.New(), rand.Reader, to, contentKey, nil)
}

// UnwrapKey RSA-OAEP-SHA256 decrypts the wrapped session key.
func UnwrapKey(wrappedKey []byte, privateKey *rsa.PrivateKey) ([]byte, error) {
	return rsa.DecryptOAEP(sha256.New(), rand.Reader, privateKey, wrappedKey, nil)
}