package main

import (
	"crypto/rand"
	"encoding/hex"
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func main() {
	if len(os.Args) < 3 {
		fmt.Fprintln(os.Stderr, "用法: payout_create <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]")
		os.Exit(2)
	}
	beneficiaryID := os.Args[1]
	bankAccountNumber := os.Args[2]
	amount := "100.00"
	buyCurrency := "USD"
	if len(os.Args) > 3 {
		amount = os.Args[3]
	}
	if len(os.Args) > 4 {
		buyCurrency = os.Args[4]
	}
	cfg, err := config.Load()
	if err != nil {
		fmt.Fprintf(os.Stderr, "加载配置失败: %v\n", err)
		os.Exit(1)
	}
	crypto, err := cfg.NewCrypto()
	if err != nil {
		fmt.Fprintf(os.Stderr, "加载密钥失败: %v\n", err)
		os.Exit(1)
	}
	client := openapi.NewClient(transport.NewGatewayClient(cfg.GatewayURL, crypto, cfg.ConnectTimeout, cfg.ReadTimeout))
	idem, _ := randomHex(16)
	req := map[string]interface{}{
		"amount":            amount,
		"buyCurrency":       buyCurrency,
		"beneficiaryId":     beneficiaryID,
		"bankAccountNumber": bankAccountNumber,
		"reason":            "COMPUTER_SERVICES",
		"idempotencyKey":    "demo-" + idem,
		"fxMode":            "DESTINATION_AMOUNT",
		"chargeType":        "ours",
	}
	out, err := client.PayoutsCreate(req)
	if err != nil {
		fmt.Fprintf(os.Stderr, "OpenAPI 出款下单失败: %v\n", err)
		os.Exit(1)
	}
	fmt.Println(out)
}

func randomHex(n int) (string, error) {
	b := make([]byte, n)
	if _, err := rand.Read(b); err != nil {
		return "", err
	}
	return hex.EncodeToString(b), nil
}