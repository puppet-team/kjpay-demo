// 更新收款人完整资料。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
)

func main() {
	demo.Run(2, 2, "<sid> <profile.json>", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	profile, err := demo.Profile(args[1])
	if err != nil {
		return "", err
	}
	client, err := demo.Client(cfg)
	if err != nil {
		return "", err
	}
	return client.BeneficiariesUpdate(args[0], profile)
}
