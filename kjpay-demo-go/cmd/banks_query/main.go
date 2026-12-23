// 银行查询。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
)

func main() {
	demo.Run(2, 2, "<individual|company> <currency>", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	client, err := demo.Client(cfg)
	if err != nil {
		return "", err
	}
	return client.BanksQuery(args[0], args[1])
}
