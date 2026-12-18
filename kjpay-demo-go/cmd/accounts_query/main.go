package main

import (
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func main() {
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
	out, err := client.AccountsQuery()
	if err != nil {
		fmt.Fprintf(os.Stderr, "OpenAPI 账户查询失败: %v\n", err)
		os.Exit(1)
	}
	fmt.Println(out)
}