// Package demo shares CLI setup across OpenAPI examples.
package demo

import (
	"encoding/json"
	"fmt"
	"os"
	"path/filepath"
	"strconv"
	"strings"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/config"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/openapi"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

func Run(min, max int, usage string, send func(*config.Config, []string) (string, error)) {
	args := os.Args[1:]
	valid := len(args) >= min && len(args) <= max
	for _, arg := range args {
		valid = valid && strings.TrimSpace(arg) != ""
	}
	if !valid {
		fmt.Fprintln(os.Stderr, "用法:", filepath.Base(os.Args[0]), usage)
		os.Exit(2)
	}
	cfg, err := config.Load()
	if err == nil {
		var out string
		out, err = send(cfg, args)
		if err == nil {
			fmt.Println(out)
			return
		}
	}
	fmt.Fprintln(os.Stderr, "OpenAPI 调用失败:", err)
	os.Exit(1)
}

func Client(cfg *config.Config) (*openapi.Client, error) {
	crypto, err := cfg.NewCrypto()
	if err != nil {
		return nil, err
	}
	return openapi.NewClient(transport.NewGatewayClient(cfg.GatewayURL, crypto, cfg.ConnectTimeout, cfg.ReadTimeout)), nil
}

func Profile(file string) (map[string]interface{}, error) {
	data, err := os.ReadFile(file)
	if err != nil {
		return nil, err
	}
	var profile map[string]interface{}
	if err := json.Unmarshal(data, &profile); err != nil {
		return nil, err
	}
	_, hasProfile := profile["profile"]
	_, hasSid := profile["sid"]
	if len(profile) == 0 || hasProfile || hasSid {
		return nil, fmt.Errorf("请提供完整的收款人 JSON 对象，不含 sid 或 profile 外层")
	}
	return profile, nil
}

func Pagination(args []string) (page, size int, filter string, err error) {
	size = 10
	if len(args) > 0 {
		page, err = strconv.Atoi(args[0])
		if err != nil || page < 0 {
			return 0, 0, "", fmt.Errorf("page 应为非负整数")
		}
	}
	if len(args) > 1 {
		size, err = strconv.Atoi(args[1])
		if err != nil || size < 1 || size > 100 {
			return 0, 0, "", fmt.Errorf("size 应为 1 到 100")
		}
	}
	if len(args) > 2 {
		filter = args[2]
	}
	return page, size, filter, nil
}
