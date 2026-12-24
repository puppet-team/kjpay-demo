package com.kjpay.demo.main.openapi;

/** 查询单个收款人详情及审核状态。 */
public final class OpenApiBeneficiaryQueryMain {

    public static void main(String[] ignored) {
        String sid = "B1"; // 替换为创建收款人返回的 data.sid

        // 确认 data.status 为 COMPLETED 后再进行询价和下单。
        DemoSupport.run(() -> DemoSupport.client().beneficiariesQueryBySid(sid));
    }

    private OpenApiBeneficiaryQueryMain() {}
}
