package main

import (
	"fmt"
	"os"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/notify"
)

func main() {
	if len(os.Args) < 5 {
		fmt.Fprintln(os.Stderr, "用法: notify_verify <notifySecret> <timestamp> <bodyJson> <signHex>")
		os.Exit(2)
	}
	ok := notify.Verify(os.Args[1], os.Args[2], os.Args[3], os.Args[4])
	if ok {
		fmt.Println("验签通过")
		return
	}
	fmt.Println("验签失败")
	os.Exit(1)
}