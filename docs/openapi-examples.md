# 全球付款 OpenAPI 联调示例

四种语言覆盖相同的 10 个接口。收款人查询、出款查询各有详情和分页两个入口。以下示例都使用 RSA2 + AES-256-GCM，文件上传单独使用请求头签名。路径和签名规则见[商户接口契约](openapi-merchant.md)。

## 先在本机验证

在 `kjpay-demo` 根目录运行。测试自动生成临时密钥，在 `127.0.0.1` 随机端口建立模拟网关，校验请求路径、业务字段、响应解密和上传签名。不会调用真实商户接口。

```bash
python3 -m venv kjpay-demo-python/.venv
source kjpay-demo-python/.venv/bin/activate
python -m pip install -e './kjpay-demo-python[dev]'
python -m pytest -q tests/test_openapi_examples.py

# 安装好 JDK 17、Maven、Go 1.22+、PHP 8.1+（含 curl、openssl）和 Composer 后可测试全部语言
mvn package
(cd kjpay-demo-php && composer install)
DEMO_LANGS=java,go,python,php python -m pytest -q tests/test_openapi_examples.py
```

`DEMO_LANGS` 可按本机环境选择，例如 `java,go`。测试程序本身需要上面的 Python 环境。Java 测试按仓库示例值检查业务报文，建议先测试，再修改源码中的示例值进行联调。

## 配置测试商户

以下命令会请求你配置的网关。**建档、更新、上传会写入数据，下单可能冻结资金并发起真实付款。** 使用测试环境和测试资料，按步骤单独执行。替换示例网关、商户号和密钥路径，核对 IP 白名单、密钥版本和产品权限。

```bash
export KJPAY_GATEWAY_URL='https://sandbox.example.invalid'
export KJPAY_MERCHANT_NO='TEST_MERCHANT'
export KJPAY_KEY_VERSION='1'
export KJPAY_PLATFORM_PUBLIC_PEM="$HOME/.kjpay/test/platform-rsa-public.pem"
export KJPAY_MERCHANT_PRIVATE_PEM="$HOME/.kjpay/test/merchant-rsa-private.pem"
```

## 选择一种语言

Java 在[对应启动类](../kjpay-demo-java/README.md)中直接修改请求参数，使用 IDEA 运行或重新打包后执行，不读取命令行参数。其余三种语言使用命令行传参。以下命令在仓库根目录执行，分别演示银行查询。

```bash
(cd kjpay-demo-java && java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.openapi.OpenApiBanksQueryMain)
(cd kjpay-demo-go && go run ./cmd/banks_query company USD)
(cd kjpay-demo-python && python examples/banks_query.py company USD)
(cd kjpay-demo-php && php examples/banks_query.php company USD)
```

按下表替换命令名或 Java 类名。最后一列仅适用于 Go、Python、PHP，尖括号为必填项，方括号为选填项。Go 命令直接传参，不加 `--`。

| 操作 | Go / Python / PHP 命令名 | Java 启动类 | 非 Java 命令行参数 |
|---|---|---|---|
| 钱包账户查询 | `accounts_query` | `OpenApiAccountsQueryMain` | 无 |
| 银行查询 | `banks_query` | `OpenApiBanksQueryMain` | `<individual\|company> <currency>` |
| 收款人必填字段 | `beneficiary_required_details` | `OpenApiBeneficiaryRequiredDetailsMain` | `<individual\|company> <currency> <beneficiaryCountry> <bankCountry> [bankId]` |
| 创建收款人 | `beneficiary_create` | `OpenApiBeneficiaryCreateMain` | `<profile.json>` |
| 收款人详情 | `beneficiary_query` | `OpenApiBeneficiaryQueryMain` | `<sid>` |
| 收付款人分页查询 | `beneficiary_list` | `OpenApiBeneficiaryListMain` | `[page] [size] [1\|2]` |
| 更新收款人完整资料 | `beneficiary_update` | `OpenApiBeneficiaryUpdateMain` | `<sid> <profile.json>` |
| 上传交易证明 | `file_upload` | `OpenApiFileUploadMain` | `<file>` |
| 出款询价 | `payout_quote` | `OpenApiPayoutQuoteMain` | `<sid> [amount] [buyCurrency]` |
| 出款下单 | `payout_create` | `OpenApiPayoutCreateMain` | `<sid> <bankAccountNumber> [amount] [buyCurrency]` |
| 出款详情 | `payout_query` | `OpenApiPayoutQueryMain` | `<orderNo> [true\|false]` |
| 出款分页查询 | `payout_list` | `OpenApiPayoutListMain` | `[page] [size] [status]` |

分页从 0 开始，每页默认 10 条，最多 100 条。收付款人类型 `1` 为收款人，`2` 为付款人。出款详情的 `sync` 控制是否尝试同步渠道状态，默认 `true`。Java 询价和下单示例在代码中设置 `12.34 USD`，其余语言默认 `100.00 USD`。询价无需传银行账号。

## 从收款人建档到查单

下面用 Python 展示数据如何传递，在 `kjpay-demo-python` 目录执行。先查看解密结果里的业务 `code`，确认是 `200` 再取 `data`。HTTP 成功和网关成功都不能单独证明付款成功。

### 1. 查余额、银行与银行要求的字段

```bash
python examples/accounts_query.py
python examples/banks_query.py company USD
python examples/beneficiary_required_details.py company USD US US
# 选定银行后，末尾可以带上银行查询返回的 bankId
# python examples/beneficiary_required_details.py company USD US US "$BANK_ID"
```

将[企业收款人样例](beneficiary.example.json)复制到仓库外，按查询结果填写 `bankDetails`。银行账号放在 `fieldName=acct_number` 的 `fieldValue` 中，用字符串保留前导零。`paymentType` 和 `routingCode` 按渠道原值填写。模板里的银行和账号为虚构数据，不能直接用于真实出款。

```bash
PROFILE_DIR=$(mktemp -d)
PROFILE="$PROFILE_DIR/beneficiary.json"
cp ../docs/beneficiary.example.json "$PROFILE"
```

### 2. 提交建档并等待审核

编辑好资料后再创建。记录返回的 `data.sid`，后续作为 `beneficiaryId` 使用。

```bash
python examples/beneficiary_create.py "$PROFILE"
```

```bash
SID='替换为返回的 sid'
python examples/beneficiary_query.py "$SID"
python examples/beneficiary_list.py 0 10 1
```

需要修改时，在原资料上编辑并提交**完整档案**。示例自动组装 `{"sid":"…","profile":{…}}`，文件内只放资料对象。详情里的账号已脱敏，不能用于覆盖完整账号。

```bash
python examples/beneficiary_update.py "$SID" "$PROFILE"
```

### 3. 询价并按需上传交易证明

收款人状态达到 `COMPLETED` 后再询价，核对 `data.feeAmount` 和 `data.totalAmount`。如需交易证明，上传后取返回的 `data.fileName`。

```bash
python examples/payout_quote.py "$SID" 12.34 USD
python examples/file_upload.py "$HOME/test-proof.pdf"
```

### 4. 单独提交一笔测试订单

Java 在 `OpenApiPayoutCreateMain` 内设置固定的 `idempotencyKey`，按需填写 `tradePic` 和 `feeAccountId`。Go、Python、PHP 使用下表中的环境变量，未指定幂等键时，每次运行会生成一个新键，发送前会在终端打印 `idempotencyKey`，请保存该值。**超时重试必须复用原键和相同业务参数**，新订单换新键。示例默认付款目的为 `COMPUTER_SERVICES`，费用承担方式为 `ours`，请核对测试银行支持的付款目的。

| 环境变量 | 取值 |
|---|---|
| `KJPAY_IDEMPOTENCY_KEY` | 本次付款的唯一业务标识，最多 80 字符 |
| `KJPAY_TRADE_PIC` | 可选，上传返回的渠道文件名 |
| `KJPAY_FEE_ACCOUNT_ID` | 扣款账户标识，同币种存在多个账户时指定 |

```bash
# 按需设置，替换为实际返回值
# export KJPAY_TRADE_PIC='渠道文件名'
# export KJPAY_FEE_ACCOUNT_ID='扣款账户标识'
KJPAY_IDEMPOTENCY_KEY='test-order-001' python examples/payout_create.py "$SID" '0012345678' 12.34 USD
```

银行账号请替换为该测试收款人的完整账号。用返回的 `data.orderNo` 查单，或分页查找历史订单。最终结果以订单状态或验签后的[出款通知](openapi-merchant.md#出款通知-hmac)为准。

```bash
ORDER_NO='替换为返回的 orderNo'
python examples/payout_query.py "$ORDER_NO" false
python examples/payout_list.py 0 10
python examples/payout_list.py 0 10 COMPLETED
```
