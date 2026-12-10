package com.kjpay.demo.method;

import com.kjpay.demo.param.IdnQueryParam;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 方法模块：印尼代付查单 {@code POST /api/rsa/idn/payout/query}。
 * 只查询，不会把未提交的订单重新送给通道。
 */
public final class IdnPayoutQueryApi {

    public static final String PATH = "/api/rsa/idn/payout/query";

    private final GatewayClient client;

    public IdnPayoutQueryApi(GatewayClient client) {
        this.client = client;
    }

    public String execute(IdnQueryParam param) throws Exception {
        return client.call(PATH, param);
    }

    public String execute(String merchantOrderNo) throws Exception {
        return execute(IdnQueryParam.of(merchantOrderNo));
    }
}
