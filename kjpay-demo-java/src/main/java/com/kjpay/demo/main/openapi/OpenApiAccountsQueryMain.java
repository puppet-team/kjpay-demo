package com.kjpay.demo.main.openapi;

/** 查询当前商户的钱包账户及余额。 */
public final class OpenApiAccountsQueryMain {

    public static void main(String[] ignored) {
        // 商户身份由网关验签确认，账户查询只需发送空 JSON 对象。
        DemoSupport.run(() -> DemoSupport.client().accountsQuery());
    }

    private OpenApiAccountsQueryMain() {}
}
