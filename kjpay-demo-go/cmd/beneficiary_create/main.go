// 创建收款人。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
)

func main() {
	demo.Run(1, 1, "<profile.json>", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	profile, err := demo.Profile(args[0])
	if err != nil {
		return "", err
	}
	client, err := demo.Client(cfg)
	if err != nil {
		return "", err
	}
	return client.BeneficiariesCreate(profile)
}
