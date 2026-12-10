package com.kjpay.demo.method;

import com.kjpay.demo.param.IdnQueryParam;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 方法模块：印尼代收查单 {@code POST /api/rsa/idn/collect/query}。
 * 只查当前商户自己的代收订单，不会重新向通道下单。
 */
public final class IdnCollectQueryApi {

    public static final String PATH = "/api/rsa/idn/collect/query";

    private final GatewayClient client;

    public IdnCollectQueryApi(GatewayClient client) {
        this.client = client;
    }

    public String execute(IdnQueryParam param) throws Exception {
        return client.call(PATH, param);
    }

    public String execute(String merchantOrderNo) throws Exception {
        return execute(IdnQueryParam.of(merchantOrderNo));
    }
}
