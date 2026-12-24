package com.kjpay.demo.main.openapi;

/** 按平台订单号查询出款详情。 */
public final class OpenApiPayoutQueryMain {

    public static void main(String[] ignored) {
        // 使用下单返回的 data.orderNo，不能填商户幂等键或渠道流水号。
        String orderNo = "PYebd6106afbb643da839ba1e44935fa23";
        boolean sync = true; // true 尝试同步渠道状态，false 仅查询平台记录

        DemoSupport.run(() -> DemoSupport.client().payoutsQueryByOrderNo(orderNo, sync));
    }

    private OpenApiPayoutQueryMain() {}
}
