package upload

import (
	"context"
	"crypto/rand"
	"crypto/rsa"
	"encoding/hex"
	"fmt"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"strings"
	"time"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

// Client performs multipart file upload with header RSA2 signing.
type Client struct {
	cfg            *config.Config
	merchantPrivate *rsa.PrivateKey
	http           *http.Client
}

// New creates an upload client from config.
func New(cfg *config.Config) (*Client, error) {
	priv, err := crypto.LoadPrivateKeyPEM(cfg.MerchantPrivateKeyPem)
	if err != nil {
		return nil, err
	}
	return &Client{
		cfg:             cfg,
		merchantPrivate: priv,
		http: &http.Client{
			Timeout: cfg.ConnectTimeout + cfg.ReadTimeout,
			CheckRedirect: func(req *http.Request, via []*http.Request) error {
				return http.ErrUseLastResponse
			},
		},
	}, nil
}

// Upload posts a local file to the OpenAPI files/upload endpoint.
func (c *Client) Upload(filePath string) (string, error) {
	info, err := os.Stat(filePath)
	if err != nil || info.IsDir() {
		return "", fmt.Errorf("文件不存在: %s", filePath)
	}
	path := openapi.FilesUpload
	timestamp := fmt.Sprintf("%d", time.Now().UnixMilli())
	nonce, err := randomNonce()
	if err != nil {
		return "", err
	}
	signFields := map[string]interface{}{
		"merchantNo": c.cfg.MerchantNo,
		"nonce":      nonce,
		"path":       path,
		"timestamp":  timestamp,
	}
	sign, err := crypto.Sign(c.merchantPrivate, crypto.Canonical(signFields))
	if err != nil {
		return "", err
	}
	fileBytes, err := os.ReadFile(filePath)
	if err != nil {
		return "", err
	}
	filename := filepath.Base(filePath)
	boundary := "----kjpay" + fmt.Sprintf("%x", time.Now().UnixNano())
	body := transport.BuildMultipart(boundary, filename, fileBytes)

	ctx, cancel := context.WithTimeout(context.Background(), c.cfg.ReadTimeout)
	defer cancel()
	url := strings.TrimRight(c.cfg.GatewayURL, "/") + path
	req, err := http.NewRequestWithContext(ctx, http.MethodPost, url, strings.NewReader(string(body)))
	if err != nil {
		return "", err
	}
	req.Header.Set("Content-Type", "multipart/form-data; boundary="+boundary)
	req.Header.Set("X-Kjpay-Merchant-No", c.cfg.MerchantNo)
	req.Header.Set("X-Kjpay-Timestamp", timestamp)
	req.Header.Set("X-Kjpay-Nonce", nonce)
	req.Header.Set("X-Kjpay-Sign", sign)
	req.Body = io.NopCloser(strings.NewReader(string(body)))
	req.ContentLength = int64(len(body))

	fmt.Printf("--> POST %s file=%s\n", url, filename)
	resp, err := c.http.Do(req)
	if err != nil {
		return "", err
	}
	defer resp.Body.Close()
	respBody, err := io.ReadAll(resp.Body)
	if err != nil {
		return "", err
	}
	fmt.Printf("<-- HTTP %d\n", resp.StatusCode)
	return string(respBody), nil
}

func randomNonce() (string, error) {
	var b [16]byte
	if _, err := rand.Read(b[:]); err != nil {
		return "", err
	}
	return hex.EncodeToString(b[:]), nil
}