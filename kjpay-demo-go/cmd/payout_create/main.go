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
	if len(os.Args) < 3 || len(os.Args) > 5 {
		fmt.Fprintln(os.Stderr, "用法: payout_create <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]")
		os.Exit(2)
	}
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
		fatal(err)
	}
	crypto, err := cfg.NewCrypto()
	if err != nil {
		fatal(err)
	}
	client := openapi.NewClient(transport.NewGatewayClient(cfg.GatewayURL, crypto, cfg.ConnectTimeout, cfg.ReadTimeout))
	key := os.Getenv("KJPAY_IDEMPOTENCY_KEY")
	if key == "" {
		key = "demo-" + randomHex(16)
	}
	fmt.Fprintln(os.Stderr, "idempotencyKey="+key)
	out, err := client.PayoutsCreate(map[string]interface{}{
		"amount":            amount,
		"buyCurrency":       buyCurrency,
		"beneficiaryId":     os.Args[1],
		"bankAccountNumber": os.Args[2],
		"reason":            "COMPUTER_SERVICES",
		"idempotencyKey":    key,
		"tradePic":          os.Getenv("KJPAY_TRADE_PIC"),
		"feeAccountId":      os.Getenv("KJPAY_FEE_ACCOUNT_ID"),
		"fxMode":            "DESTINATION_AMOUNT",
		"chargeType":        "ours",
	})
	if err != nil {
		fatal(err)
	}
	fmt.Println(out)
}

func fatal(err error) {
	fmt.Fprintf(os.Stderr, "OpenAPI 出款下单失败: %v\n", err)
	os.Exit(1)
}

func randomHex(n int) string {
	b := make([]byte, n)
	_, _ = rand.Read(b)
	return hex.EncodeToString(b)
}
