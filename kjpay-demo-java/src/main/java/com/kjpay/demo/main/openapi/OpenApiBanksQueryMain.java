package com.kjpay.demo.main.openapi;

/** 按收款人类型和币种查询可用银行。 */
public final class OpenApiBanksQueryMain {

    public static void main(String[] ignored) {
        String beneficiaryEntityType = "company"; // 收款人类型，company 企业，individual 个人
        String currency = "USD";                  // 收款币种，三位大写代码

        // 选定银行后，可将返回的 bankId 用于查询该银行的必填字段。
        DemoSupport.run(() -> DemoSupport.client().banksQuery(beneficiaryEntityType, currency));
    }

    private OpenApiBanksQueryMain() {}
}
