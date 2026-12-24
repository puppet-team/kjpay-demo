# kjpay-demo · 商户侧联调 SDK / Demo

[全球付款联调指南](docs/openapi-examples.md)覆盖 10 个商户接口，提供 Java、Go、Python、PHP 的运行命令、收款人模板和本地模拟网关测试。

演示商户如何调用 **kjpay-gateway-api**（信封加解密）及 **全球付款 OpenAPI**。只做联调演示，不被业务服务依赖。

```
kjpay-demo/
├── docs/openapi-merchant.md   # OpenAPI 契约（路径/信封/上传头签/通知 HMAC）
├── kjpay-demo-java/           # Java 17 SDK + Demo（印尼收单 + 全球付款 OpenAPI）
├── kjpay-demo-php/            # PHP 8 SDK + Demo
├── kjpay-demo-go/             # Go SDK + Demo
└── kjpay-demo-python/         # Python SDK + Demo
```

| 模块 | 语言 | 说明 |
|------|------|------|
| [kjpay-demo-java](kjpay-demo-java/README.md) | Java 17 | RSA2 + AES-256-GCM；Maven 聚合构建 |
| [kjpay-demo-php](kjpay-demo-php/README.md) | PHP 8.1+ | Composer 包 |
| [kjpay-demo-go](kjpay-demo-go/README.md) | Go 1.21+ | Go module |
| [kjpay-demo-python](kjpay-demo-python/README.md) | Python 3.10+ | pip / pyproject |

各语言均实现：JSON 信封请求/响应、OpenAPI 业务方法、文件上传头签名、出款通知 HMAC 验签。算法细节见 [docs/openapi-merchant.md](docs/openapi-merchant.md)。

## 分支

开发分支与其它 kjpay 仓库对齐：`dev_20261215`。

## 构建（Java）

```bash
mvn clean package
mvn -pl kjpay-demo-java test
```

PHP / Go / Python 见各自模块 README。
