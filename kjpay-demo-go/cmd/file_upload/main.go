// 上传交易证明。
package main

import (
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/internal/demo"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/upload"
)

func main() {
	demo.Run(1, 1, "<file>", send)
}

func send(cfg *config.Config, args []string) (string, error) {
	client, err := upload.New(cfg)
	if err != nil {
		return "", err
	}
	return client.Upload(args[0])
}
