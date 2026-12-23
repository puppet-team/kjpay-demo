package main

import (
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func main() {
	if len(os.Args) < 2 || len(os.Args) > 4 {
		fmt.Fprintln(os.Stderr, "用法: payout_quote <beneficiaryId> [amount] [buyCurrency]")
		os.Exit(2)
	}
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
		fatal(err)
	}
	crypto, err := cfg.NewCrypto()
	if err != nil {
		fatal(err)
	}
	client := openapi.NewClient(transport.NewGatewayClient(cfg.GatewayURL, crypto, cfg.ConnectTimeout, cfg.ReadTimeout))
	out, err := client.PayoutsQuote(map[string]interface{}{
		"amount":        amount,
		"buyCurrency":   buyCurrency,
		"beneficiaryId": os.Args[1],
		"fxMode":        "DESTINATION_AMOUNT",
	})
	if err != nil {
		fatal(err)
	}
	fmt.Println(out)
}

func fatal(err error) {
	fmt.Fprintf(os.Stderr, "OpenAPI 出款询价失败: %v\n", err)
	os.Exit(1)
}
