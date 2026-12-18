package config

import (
	"bufio"
	"os"
	"path/filepath"
	"strconv"
	"strings"
	"time"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
)

const defaultConfigFile = "../kjpay-demo-java/src/main/resources/kjpay-demo.properties"

// Config holds merchant gateway connection settings.
type Config struct {
	GatewayURL            string
	MerchantNo            string
	KeyVersion            string
	PlatformPublicKeyPem  string
	MerchantPrivateKeyPem string
	NotifySecret          string
	ConnectTimeout        time.Duration
	ReadTimeout           time.Duration
}

// Load reads properties file (optional) with environment variable overrides.
func Load() (*Config, error) {
	return LoadFrom(os.Getenv("KJPAY_CONFIG_FILE"))
}

// LoadFrom loads config from a properties file path; empty uses default relative path.
func LoadFrom(location string) (*Config, error) {
	props := map[string]string{}
	if location == "" {
		location = defaultConfigFile
	}
	if fileProps, err := readProperties(location); err == nil {
		for k, v := range fileProps {
			props[k] = v
		}
	}
	certDir := filepath.Join(filepath.Dir(location), "cert")
	defaultPlatform := filepath.Join(certDir, "platform-rsa-public.pem")
	defaultMerchant := filepath.Join(certDir, "merchant-rsa-private.pem")

	cfg := &Config{
		GatewayURL:            trimSlash(value(props, "kjpay.gateway.url", "http://127.0.0.1:9000", "KJPAY_GATEWAY_URL")),
		MerchantNo:            value(props, "kjpay.merchant.no", "KJ1796793578957856", "KJPAY_MERCHANT_NO"),
		KeyVersion:            value(props, "kjpay.merchant.key-version", "1", "KJPAY_KEY_VERSION"),
		PlatformPublicKeyPem:  value(props, "kjpay.cert.platform-public-key", defaultPlatform, "KJPAY_PLATFORM_PUBLIC_PEM"),
		MerchantPrivateKeyPem: value(props, "kjpay.cert.merchant-private-key", defaultMerchant, "KJPAY_MERCHANT_PRIVATE_PEM"),
		NotifySecret:          value(props, "kjpay.notify.secret", "", "KJPAY_NOTIFY_SECRET"),
		ConnectTimeout:        durationMs(props, "kjpay.http.connect-timeout-ms", 10000, "KJPAY_HTTP_CONNECT_TIMEOUT_MS"),
		ReadTimeout:           durationMs(props, "kjpay.http.read-timeout-ms", 30000, "KJPAY_HTTP_READ_TIMEOUT_MS"),
	}
	return cfg, nil
}

// NewCrypto builds EnvelopeCrypto from PEM paths in config.
func (c *Config) NewCrypto() (*crypto.EnvelopeCrypto, error) {
	platform, err := crypto.LoadPublicKeyPEM(c.PlatformPublicKeyPem)
	if err != nil {
		return nil, err
	}
	merchant, err := crypto.LoadPrivateKeyPEM(c.MerchantPrivateKeyPem)
	if err != nil {
		return nil, err
	}
	return crypto.NewEnvelopeCrypto(platform, merchant, c.MerchantNo, c.KeyVersion), nil
}

func value(props map[string]string, key, fallback, envName string) string {
	if envName != "" {
		if env := strings.TrimSpace(os.Getenv(envName)); env != "" {
			return env
		}
	}
	if v, ok := props[key]; ok && strings.TrimSpace(v) != "" {
		return strings.TrimSpace(v)
	}
	return fallback
}

func durationMs(props map[string]string, key string, fallback int, envName string) time.Duration {
	if envName != "" {
		if env := strings.TrimSpace(os.Getenv(envName)); env != "" {
			if ms, err := strconv.ParseInt(env, 10, 64); err == nil {
				return time.Duration(ms) * time.Millisecond
			}
		}
	}
	if v, ok := props[key]; ok && strings.TrimSpace(v) != "" {
		if ms, err := strconv.ParseInt(strings.TrimSpace(v), 10, 64); err == nil {
			return time.Duration(ms) * time.Millisecond
		}
	}
	return time.Duration(fallback) * time.Millisecond
}

func trimSlash(url string) string {
	url = strings.TrimSpace(url)
	for strings.HasSuffix(url, "/") {
		url = url[:len(url)-1]
	}
	return url
}

func readProperties(path string) (map[string]string, error) {
	f, err := os.Open(path)
	if err != nil {
		return nil, err
	}
	defer f.Close()
	out := map[string]string{}
	sc := bufio.NewScanner(f)
	for sc.Scan() {
		line := strings.TrimSpace(sc.Text())
		if line == "" || strings.HasPrefix(line, "#") {
			continue
		}
		i := strings.IndexByte(line, '=')
		if i < 0 {
			continue
		}
		out[strings.TrimSpace(line[:i])] = strings.TrimSpace(line[i+1:])
	}
	return out, sc.Err()
}