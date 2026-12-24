package com.kjpay.demo.main.openapi;

/** 查询收款人建档时必须提供的银行字段及校验规则。 */
public final class OpenApiBeneficiaryRequiredDetailsMain {

    public static void main(String[] ignored) {
        String beneficiaryEntityType = "company"; // 收款人类型，company 企业，individual 个人
        String currency = "USD";                  // 收款币种，三位大写代码
        String beneficiaryCountry = "US";         // 收款人所在国家，两位国家代码
        String bankCountry = "US";                // 开户银行所在国家
        String bankId = null;                     // 可选，填写银行查询返回的 bankId

        DemoSupport.run(() -> DemoSupport.client().beneficiariesRequiredDetails(
                beneficiaryEntityType, currency, beneficiaryCountry, bankCountry, bankId));
    }

    private OpenApiBeneficiaryRequiredDetailsMain() {}
}
