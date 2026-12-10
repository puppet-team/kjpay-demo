# kjpay-demo · 联调演示工程（聚合父 POM）

本仓库演示商户侧如何调用 **kjpay-gateway-api**，只做联调演示，不被业务服务依赖。

```
kjpay-demo/                     # packaging=pom，聚合模块与统一版本管理
└── kjpay-demo-java/            # Java 商户侧 Demo（信封加解密 + 四个印尼收单接口）
```

## 子模块

| 模块 | 语言 | 说明 |
|------|------|------|
| [kjpay-demo-java](kjpay-demo-java/README.md) | Java 17 | RSA2 + AES-256-GCM 信封的商户侧调用示例，一个接口一个启动类与测试类 |

新增其他语言或形态的 Demo（如 Python、PHP、Postman）时，在本目录平级加子模块并在父 POM 的 `<modules>` 中登记。

## 构建

```bash
mvn clean package          # 构建全部子模块（离线用例随 package 执行）
mvn -pl kjpay-demo-java test
```
