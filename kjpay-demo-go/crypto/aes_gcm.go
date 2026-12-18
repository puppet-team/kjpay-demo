package crypto

import (
	"crypto/aes"
	"crypto/cipher"
	"crypto/rand"
	"fmt"
	"io"
)

const (
	KeyBytes  = 32
	IVLength  = 12
	TagBits   = 128
	nonceBytes = 16
)

// NewContentKey returns a fresh 32-byte AES session key.
func NewContentKey() ([]byte, error) {
	return RandomBytes(KeyBytes)
}

// Encrypt seals plain as IV(12) || ciphertext || tag(16).
func Encrypt(contentKey, plain []byte) ([]byte, error) {
	block, err := aes.NewCipher(contentKey)
	if err != nil {
		return nil, err
	}
	gcm, err := cipher.NewGCM(block)
	if err != nil {
		return nil, err
	}
	iv, err := RandomBytes(IVLength)
	if err != nil {
		return nil, err
	}
	cipherWithTag := gcm.Seal(nil, iv, plain, nil)
	packed := make([]byte, len(iv)+len(cipherWithTag))
	copy(packed, iv)
	copy(packed[len(iv):], cipherWithTag)
	return packed, nil
}

// Decrypt opens a packed IV || ciphertext || tag blob.
func Decrypt(contentKey, packed []byte) ([]byte, error) {
	if len(packed) <= IVLength {
		return nil, fmt.Errorf("data 长度非法，至少需要 IV + 16 字节 tag")
	}
	iv := packed[:IVLength]
	cipherWithTag := packed[IVLength:]
	block, err := aes.NewCipher(contentKey)
	if err != nil {
		return nil, err
	}
	gcm, err := cipher.NewGCM(block)
	if err != nil {
		return nil, err
	}
	return gcm.Open(nil, iv, cipherWithTag, nil)
}

// RandomBytes reads n cryptographic random bytes.
func RandomBytes(n int) ([]byte, error) {
	b := make([]byte, n)
	if _, err := io.ReadFull(rand.Reader, b); err != nil {
		return nil, err
	}
	return b, nil
}

// NonceHex returns 16 random bytes as lowercase hex (32 chars).
func NonceHex() (string, error) {
	b, err := RandomBytes(nonceBytes)
	if err != nil {
		return "", err
	}
	return ToHex(b), nil
}

// ToHex encodes bytes as lowercase hex.
func ToHex(bytes []byte) string {
	const hexdigits = "0123456789abcdef"
	sb := make([]byte, len(bytes)*2)
	for i, b := range bytes {
		sb[i*2] = hexdigits[(b>>4)&0xF]
		sb[i*2+1] = hexdigits[b&0xF]
	}
	return string(sb)
}