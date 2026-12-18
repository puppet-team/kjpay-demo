package main

import (
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func main() {
	if len(os.Args) < 2 {
		fmt.Fprintln(os.Stderr, "用法: payout_quote <beneficiaryId> [amount] [buyCurrency]")
		os.Exit(2)
	}
	beneficiaryID := os.Args[1]
	amount := "100.00"
	buyCurrency := "USD"
	if len(os.Args) > 2 {
		amount = os.Args[2]
	}
	if len(os.Args) > 3 {
		buyCurrency = os.Args[3]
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
	req := map[string]interface{}{
		"amount":        amount,
		"buyCurrency":   buyCurrency,
		"beneficiaryId": beneficiaryID,
		"fxMode":        "DESTINATION_AMOUNT",
	}
	out, err := client.PayoutsQuote(req)
	if err != nil {
		fmt.Fprintf(os.Stderr, "OpenAPI 询价失败: %v\n", err)
		os.Exit(1)
	}
	fmt.Println(out)
}