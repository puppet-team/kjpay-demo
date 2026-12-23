# kjpay-demo-java · 网关 API 商户侧 Java Demo

全球付款的 10 个接口和 12 个调用示例见[联调指南](../docs/openapi-examples.md)。

本模块还演示商户如何调用 **kjpay-gateway-api** 的印尼代收/代付接口（接口定义见
[kjpay-idn.openapi.yaml](../../kjpay-gateway-api/doc/apifox/kjpay-idn.openapi.yaml)）：
业务明文 JSON 按网关约定包成 **RSA2 + AES-256-GCM 信封**发送，再把响应信封验签解密回业务 JSON。

加解密逻辑与网关 `RsaAesCryptoStrategy`（`AesUtil` / `RsaUtil` / `SignUtil`）及
[apifox-envelope.js](../../kjpay-gateway-api/doc/apifox/apifox-envelope.js) 逐字节对齐。

## 包结构（按职责分包）

```
src/main/java/com/kjpay/demo/
├── config/                     # 配置模块
│   └── DemoConfig.java         # 读 kjpay-demo.properties + 环境变量覆盖，装载密钥
├── crypto/                     # 加密模块
│   ├── EnvelopeCrypto.java     # 信封组包/拆包门面（seal / openResponse）
│   ├── AesGcm.java             # AES-256-GCM 内容层，IV(12) ‖ 密文 ‖ tag(16)
│   ├── RsaEnvelope.java        # RSA-OAEP(SHA-256, MGF1-SHA-256) 数字信封
│   ├── RsaSigner.java          # RSA2 签名/验签 + 签名串构造（canonical）
│   └── PemKeyLoader.java       # PEM 读取（classpath 配置目录 或 绝对路径）
├── transport/                  # 通信模块
│   └── GatewayClient.java      # 封信封 → HTTP POST 网关 → 解响应信封
├── param/                      # 参数模块（信封 data 里的业务明文）
│   ├── BizParam.java           # 参数抽象：plainFields / plainJson
│   ├── IdnCollectParam.java    # 代收下单 IdnCollectPlain
│   ├── IdnPayoutParam.java     # 代付下单 IdnPayoutPlain
│   └── IdnQueryParam.java      # 查单 IdnQueryPlain
├── method/                     # 方法模块（一个接口一个类）
│   ├── openapi/               # 全球付款 SDK 和文件上传
│   ├── IdnCollectApi.java      # POST /api/rsa/idn/collect
│   ├── IdnCollectQueryApi.java # POST /api/rsa/idn/collect/query
│   ├── IdnPayoutApi.java       # POST /api/rsa/idn/payout
│   └── IdnPayoutQueryApi.java  # POST /api/rsa/idn/payout/query
└── main/                       # 启动类（一个接口一个可执行入口）
    ├── openapi/               # 全球付款示例
    ├── IdnCollectMain.java
    ├── IdnCollectQueryMain.java
    ├── IdnPayoutMain.java
    ├── IdnPayoutQueryMain.java
    ├── IdnCollectFlowMain.java # 代收下单 → 自动查单闭环
    └── EnvelopeToolMain.java   # seal / open / raw 报文调试
```

```
src/main/resources/
├── kjpay-demo.properties       # 配置目录：网关地址、商户号、密钥位置、超时
└── cert/
    └── platform-rsa-public.pem # 平台公钥用于加密请求信封、验证响应签名

~/.kjpay/kjpay-demo-java/<商户号>/
├── merchant-rsa-private.pem    # 商户私钥用于签名请求、解密响应
└── merchant-rsa-public.pem     # 商户公钥供管理系统配置
```

## 商户密钥

已有密钥时，直接使用对应的商户公钥。首次联调可用以下命令生成 RSA 密钥对。
将 `<商户号>` 替换为当前商户号。目录已存在时命令会停止，避免覆盖原有密钥。

```bash
(
  set -e
  umask 077
  dir="$HOME/.kjpay/kjpay-demo-java/<商户号>"
  mkdir -p "$HOME/.kjpay/kjpay-demo-java"
  mkdir "$dir"
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out "$dir/merchant-rsa-private.pem"
  openssl pkey -in "$dir/merchant-rsa-private.pem" -pubout -out "$dir/merchant-rsa-public.pem"
  cat "$dir/merchant-rsa-public.pem"
)
```

在管理系统「商户 API 配置 → OpenAPI 网关公钥」选择对应商户和 `RSA2`，将包含首尾标记的完整公钥粘贴到「商户公钥 PEM」，启用并保存。保存前确认没有其他客户端依赖旧公钥。保存后核对服务端显示的密钥版本，必要时用 `KJPAY_KEY_VERSION` 指定。

## 在 IDEA 中运行

1. 配置测试商户的网关、商户号和密钥，见下方配置说明。私钥留在仓库外。
2. 打开对应的启动类，按中文注释修改请求前的变量或 `request.put(...)`。所有 Java 示例都忽略命令行参数，IDEA 的 Program arguments 留空。
3. 直接运行该类的 `main` 方法。成功时查看解密后的业务响应，先核对 `code`，再取 `data` 中的结果。

**请先核对网关环境。** 创建、更新、上传和下单会发送实际请求，出款可能冻结资金。只想离线查看请求信封时，可用 `EnvelopeToolMain` 的默认 `seal` 模式。

## 全球付款 OpenAPI

[示例源码目录](src/main/java/com/kjpay/demo/main/openapi)中的每个启动类都可独立运行。业务顺序和返回字段见[全球付款联调指南](../docs/openapi-examples.md)。

| 启动类 | 请求前的设置 |
|---|---|
| `OpenApiAccountsQueryMain` | 无业务参数，按商户身份查询账户 |
| `OpenApiBanksQueryMain` | 收款人类型、收款币种 |
| `OpenApiBeneficiaryRequiredDetailsMain` | 收款人类型、币种、两个国家代码以及可选的银行编号 |
| `OpenApiBeneficiaryCreateMain` | 在 [BeneficiaryProfile.company()](src/main/java/com/kjpay/demo/main/openapi/BeneficiaryProfile.java) 填写企业资料和银行明细 |
| `OpenApiBeneficiaryQueryMain` | 填写创建返回的 `sid`，查看审核状态 |
| `OpenApiBeneficiaryListMain` | 页码从 0 开始，设置每页条数和收付款人类型 |
| `OpenApiBeneficiaryUpdateMain` | 填写 `sid` 和完整资料，再覆盖需要修改的字段 |
| `OpenApiFileUploadMain` | 指定文件路径，默认读取工作目录的 `proof.pdf` |
| `OpenApiPayoutQuoteMain` | 填写已审核收款人的 `sid`、金额、币种和计价方式 |
| `OpenApiPayoutCreateMain` | 核对询价参数，填写完整账号、用途、幂等键等，按需设置 `tradePic`、`feeAccountId` |
| `OpenApiPayoutQueryMain` | 下单返回的 `orderNo` 和是否同步渠道状态的 `sync` |
| `OpenApiPayoutListMain` | 页码、每页条数、状态筛选条件 |
| `OpenApiNotifyVerifyMain` | 本地验签，内置一组虚构的通知密钥、时间戳、原文和签名 |

Java 出款示例中的 `idempotencyKey` 是固定示例值。每笔新付款需要使用新键，超时重试同一笔时保留原键和业务参数。印尼代收、代付示例同样需要为新订单修改 `merchantOrderNo`，查单时填写原订单号。

## 命令行运行

在 `kjpay-demo-java` 目录执行。修改源码后重新打包，运行时只指定类名。

```bash
mvn package
JAR=target/kjpay-demo-java.jar
java -cp "$JAR" com.kjpay.demo.main.openapi.OpenApiNotifyVerifyMain
# 配好测试网关后，按需执行单个示例
# java -cp "$JAR" com.kjpay.demo.main.openapi.OpenApiBanksQueryMain
# java -cp "$JAR" com.kjpay.demo.main.openapi.OpenApiPayoutQueryMain
```

印尼示例在 [main 目录](src/main/java/com/kjpay/demo/main)。`IdnCollectMain` 和 `IdnCollectFlowMain` 共用 `IdnCollectMain.checkout()` 的收银台资料。代付请修改 `IdnPayoutMain` 中的银行及收款人字段。两类下单均需替换示例回调地址。

报文调试时，在 `EnvelopeToolMain` 中设置 `command`、`path`、`json` 或文件路径 `file`。`seal` 在本地组装信封，`open` 解密响应，`raw` 会发送请求。

## 代码里怎么调用

```java
DemoConfig config = DemoConfig.load();                       // 配置模块
EnvelopeCrypto crypto = config.newCrypto();                  // 加密模块
GatewayClient client = new GatewayClient(config, crypto);    // 通信模块

String bizJson = new IdnCollectApi(client)                   // 方法模块
        .execute(IdnCollectParam.builder("M20261210001")     // 参数模块
                .amount(20000)
                .mode(IdnCollectParam.MODE_VA)
                .method("BCA")
                .notifyUrl("https://your.host/idn/notify")
                .build());

// 全球付款 OpenAPI
String accounts = new OpenApiClient(client).accountsQuery();
```

## 配置与环境变量

配置文件 `src/main/resources/kjpay-demo.properties` 提供默认值，同名环境变量优先；
也可以用 `-Dkjpay.demo.config=/etc/kjpay/kjpay-demo.properties` 指向工程外的配置文件。

| 配置项 | 环境变量 | 配置文件未指定时的默认值 |
|--------|----------|--------|
| `kjpay.gateway.url` | `KJPAY_GATEWAY_URL` | `http://127.0.0.1:9000` |
| `kjpay.merchant.no` | `KJPAY_MERCHANT_NO` | `M20240001` |
| `kjpay.merchant.key-version` | `KJPAY_KEY_VERSION` | `1` |
| `kjpay.cert.platform-public-key` | `KJPAY_PLATFORM_PUBLIC_PEM` | `cert/platform-rsa-public.pem` |
| `kjpay.cert.merchant-private-key` | `KJPAY_MERCHANT_PRIVATE_PEM` | `~/.kjpay/kjpay-demo-java/<商户号>/merchant-rsa-private.pem` |
| `kjpay.http.connect-timeout-ms` | — | `10000` |
| `kjpay.http.read-timeout-ms` | — | `30000` |

证书位置既支持 classpath 相对路径（配置目录内），也支持绝对文件路径。
测试样例私钥只在 `src/test/resources` 中使用。商户私钥请保存在工程外，使用 PKCS#8 PEM 格式。不要上传私钥或将其放入 JAR。

## 测试

```bash
mvn test                                              # 离线用例：加密分包、配置装载、参数与信封字段
mvn test -DenableGateway=true                         # 追加真实调用网关的联调用例（需网关在线）
mvn test -DenableGateway=true -DmerchantOrderNo=M123   # 查单类联调用例带上已有订单号
```

- `crypto/EnvelopeCryptoTest`：测试内自造平台/商户密钥对，模拟网关侧完成「请求信封验签解密」与「响应信封解密验签」双向对拍，篡改后验签必须失败。
- `config/DemoConfigTest`：确认配置目录里的 properties 与 `cert/` 能装载出可用密钥。
- `api/*ApiTest`：每个接口一个测试类，离线部分校验业务明文字段与信封必填字段，联调部分用 `@EnabledIfSystemProperty(named="enableGateway")` 控制，默认跳过。

联调用例返回 `请求未经过网关验签` 时，是网关与 kjpay-server 的下游令牌没配齐，与商户侧报文无关：
两侧都读 `${KJPAY_GATEWAY_DOWNSTREAM_TOKEN:}`（≥32 位且必须一致，且 TCP 对端要落在 `kjpay.gateway.downstream-peers`）。
IDEA 启动时两个服务的工作目录都是仓库根，把令牌写进根目录 `config/application.properties`（已 Git 忽略）后重启两个服务即可，
不用改运行配置、也不受 IDEA 覆写 `workspace.xml` 影响。

## 信封协议速览

1. 随机生成 32 字节会话密钥 + 12 字节 IV，`AES-256-GCM` 加密业务 JSON；
   `data = Base64(IV ‖ 密文 ‖ 16字节tag)`。
2. 会话密钥用**平台公钥** `RSA-OAEP(SHA-256, MGF1-SHA-256)` 加密 → `key`。
   注意 JDK 的 `OAEPWithSHA-256AndMGF1Padding` 默认 MGF1 是 SHA-1，必须显式传
   `OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, ...)`（见 `RsaEnvelope`）。
3. 签名串 = 除 `sign` 外全部非空字段按 key ASCII 升序拼 `k=v&k=v`，商户私钥 `SHA256withRSA` → `sign`。
4. `timestamp` 毫秒（默认 5 分钟有效），`nonce` 不可重复（Redis 防重放）。
5. 响应方向相反：平台私钥签名 / 平台公钥验签，商户公钥加密 / 商户私钥解密。
   网关层 `code=0000` 表示信封处理成功，业务结果在解密后的 `data` 里（业务 `code=200`）。

## 接口业务约束（摘自 OpenAPI）

- 代收 `mode`：`CHECKOUT` / `VA` / `WALLET` / `QRIS`；VA 测试通道仅支持 `BCA`；
  WALLET 支持 `QRIS/OVO/DANA/LINKAJA/SHOPEEPAY`；OVO 手机号须 `08` 开头 + 8~12 位数字。
- `notifyUrl` 必须公网 https。
- 代付下单会冻结 IDR 本金和手续费；通道明确拒绝才解冻并失败，超时保持处理中。
- 查单只查本商户订单，不会重新向通道下单。
