package transport

import (
	"bytes"
	"context"
	"fmt"
	"io"
	"net/http"
	"strings"
	"time"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
)

// GatewayClient POSTs sealed JSON envelopes to kjpay-gateway-api.
type GatewayClient struct {
	BaseURL     string
	Crypto      *crypto.EnvelopeCrypto
	HTTP        *http.Client
	ReadTimeout time.Duration
	Log         func(format string, args ...interface{})
}

// NewGatewayClient constructs a client from base URL, envelope crypto, and timeouts.
func NewGatewayClient(baseURL string, envelope *crypto.EnvelopeCrypto, connectTimeout, readTimeout time.Duration) *GatewayClient {
	return &GatewayClient{
		BaseURL: strings.TrimRight(baseURL, "/"),
		Crypto:  envelope,
		ReadTimeout: readTimeout,
		HTTP: &http.Client{
			Timeout: connectTimeout + readTimeout,
			Transport: &http.Transport{
				Proxy: http.ProxyFromEnvironment,
			},
			CheckRedirect: func(req *http.Request, via []*http.Request) error {
				return http.ErrUseLastResponse
			},
		},
		Log: func(format string, args ...interface{}) { fmt.Printf(format+"\n", args...) },
	}
}

// Call sends plaintext business JSON to path and returns decrypted business JSON.
func (g *GatewayClient) Call(path string, plainJSON string) (string, error) {
	envelope, err := g.Crypto.Seal(plainJSON)
	if err != nil {
		return "", err
	}
	body, err := crypto.ToJSON(envelope)
	if err != nil {
		return "", err
	}
	if g.Log != nil {
		g.Log("--> POST %s%s", g.BaseURL, path)
		g.Log("    信封: %s", abbreviate(body))
	}
	ctx, cancel := context.WithTimeout(context.Background(), g.ReadTimeout)
	defer cancel()
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, g.BaseURL+path, strings.NewReader(body))
	if err != nil {
		return "", err
	}
	req.Header.Set("Content-Type", "application/json")
	resp, err := g.HTTP.Do(req)
	if err != nil {
		return "", err
	}
	defer resp.Body.Close()
	respBody, err := io.ReadAll(resp.Body)
	if err != nil {
		return "", err
	}
	if g.Log != nil {
		g.Log("<-- HTTP %d", resp.StatusCode)
	}
	if resp.StatusCode != http.StatusOK {
		return string(respBody), nil
	}
	return g.Crypto.OpenResponse(string(respBody))
}

func abbreviate(json string) string {
	if len(json) <= 400 {
		return json
	}
	return json[:400] + fmt.Sprintf("...(%d chars)", len(json))
}

// BuildMultipart assembles a single-file multipart body (used by upload package tests).
func BuildMultipart(boundary, filename string, fileBytes []byte) []byte {
	var buf bytes.Buffer
	fmt.Fprintf(&buf, "--%s\r\n", boundary)
	fmt.Fprintf(&buf, "Content-Disposition: form-data; name=\"file\"; filename=\"%s\"\r\n", filename)
	buf.WriteString("Content-Type: application/octet-stream\r\n\r\n")
	buf.Write(fileBytes)
	fmt.Fprintf(&buf, "\r\n--%s--\r\n", boundary)
	return buf.Bytes()
}