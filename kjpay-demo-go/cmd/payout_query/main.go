package main

import (
	"fmt"
	"os"
	"strconv"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func main() {
	if len(os.Args) < 2 {
		fmt.Fprintln(os.Stderr, "用法: payout_query <orderNo> [sync=true|false]")
		os.Exit(2)
	}
	sync := true
	if len(os.Args) > 2 {
		v, err := strconv.ParseBool(os.Args[2])
		if err != nil {
			fmt.Fprintf(os.Stderr, "sync 参数无效: %v\n", err)
			os.Exit(2)
		}
		sync = v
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
	out, err := client.PayoutsQueryByOrderNo(os.Args[1], sync)
	if err != nil {
		fatal(err)
	}
	fmt.Println(out)
}

func fatal(err error) {
	fmt.Fprintf(os.Stderr, "OpenAPI 出款查询失败: %v\n", err)
	os.Exit(1)
}
