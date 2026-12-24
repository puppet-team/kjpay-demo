package com.kjpay.demo.main.openapi;

/** 分页查询收付款人。 */
public final class OpenApiBeneficiaryListMain {

    public static void main(String[] ignored) {
        int page = 0;  // 页码，从 0 开始
        int size = 10; // 每页条数，范围为 1 到 100
        String beneficiaryType = "1"; // 1 收款人，2 付款人，null 查询全部

        DemoSupport.run(() -> {
            DemoSupport.checkPage(page, size);
            return DemoSupport.client().beneficiariesQueryPage(page, size, beneficiaryType);
        });
    }

    private OpenApiBeneficiaryListMain() {}
}
