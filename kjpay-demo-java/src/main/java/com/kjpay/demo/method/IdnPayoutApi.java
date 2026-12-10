package com.kjpay.demo.method;

import com.kjpay.demo.param.IdnPayoutParam;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 方法模块：印尼代付下单 {@code POST /api/rsa/idn/payout}。
 *
 * <p>下单会冻结 IDR 本金和手续费；通道明确拒绝才解冻并失败，超时保持处理中。</p>
 */
public final class IdnPayoutApi {

    public static final String PATH = "/api/rsa/idn/payout";

    private final GatewayClient client;

    public IdnPayoutApi(GatewayClient client) {
        this.client = client;
    }

    public String execute(IdnPayoutParam param) throws Exception {
        return client.call(PATH, param);
    }

    /** 便捷入口：BCA 银行卡代付。 */
    public String executeBca(String merchantOrderNo) throws Exception {
        return execute(IdnPayoutParam.bca(merchantOrderNo));
    }
}
