package com.kjpay.demo.main.openapi;

/** 分页查询当前商户的出款订单。 */
public final class OpenApiPayoutListMain {

    public static void main(String[] ignored) {
        int page = 0;  // 页码，从 0 开始
        int size = 10; // 每页条数，范围为 1 到 100
        String status = "COMPLETED"; // 订单状态，填 null 查询所有状态

        DemoSupport.run(() -> {
            DemoSupport.checkPage(page, size);
            return DemoSupport.client().payoutsQueryPage(status, page, size);
        });
    }

    private OpenApiPayoutListMain() {}
}
