package main

import (
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/notify"
)

func main() {
	if len(os.Args) < 3 {
		fmt.Fprintln(os.Stderr, "用法: notify_verify <timestamp> <bodyJson> [signHex]")
		os.Exit(2)
	}
	cfg, err := config.Load()
	if err != nil {
		fmt.Fprintf(os.Stderr, "加载配置失败: %v\n", err)
		os.Exit(1)
	}
	ts := os.Args[1]
	body := os.Args[2]
	var sign string
	if len(os.Args) > 3 {
		sign = os.Args[3]
	} else {
		var err error
		sign, err = notify.HMACSha256Hex(cfg.NotifySecret, ts+"\n"+body)
		if err != nil {
			fmt.Fprintf(os.Stderr, "计算签名失败: %v\n", err)
			os.Exit(1)
		}
		fmt.Println("computedSign=", sign)
	}
	ok := notify.Verify(cfg.NotifySecret, ts, body, sign)
	fmt.Println("verify=", ok)
	if !ok {
		os.Exit(1)
	}
}
