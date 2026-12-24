// 收付款人分页查询。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
)

func main() {
	demo.Run(0, 3, "[page] [size] [1|2]", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	page, size, filter, err := demo.Pagination(args)
	if err != nil {
		return "", err
	}
	client, err := demo.Client(cfg)
	if err != nil {
		return "", err
	}
	return client.BeneficiariesQueryPage(page, size, filter)
}
