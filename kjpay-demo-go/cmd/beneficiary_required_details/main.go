// 收款人必填字段。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
)

func main() {
	demo.Run(4, 5, "<individual|company> <currency> <beneficiaryCountry> <bankCountry> [bankId]", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	bankID := ""
	if len(args) == 5 {
		bankID = args[4]
	}
	client, err := demo.Client(cfg)
	if err != nil {
		return "", err
	}
	return client.BeneficiariesRequiredDetails(args[0], args[1], args[2], args[3], bankID)
}
