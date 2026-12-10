package com.kjpay.demo.method;

import com.kjpay.demo.param.IdnCollectParam;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 方法模块：印尼代收下单 {@code POST /api/rsa/idn/collect}。
 *
 * <p>一个接口一个类，只负责「路径 + 参数类型 + 调用」，加解密在 {@link GatewayClient} 与 crypto 包里。</p>
 */
public final class IdnCollectApi {

    public static final String PATH = "/api/rsa/idn/collect";

    private final GatewayClient client;

    public IdnCollectApi(GatewayClient client) {
        this.client = client;
    }

    /** @return 解密后的业务 JSON（IdnOrderResult） */
    public String execute(IdnCollectParam param) throws Exception {
        return client.call(PATH, param);
    }

    /** 便捷入口：CHECKOUT 收银台下单。 */
    public String executeCheckout(String merchantOrderNo) throws Exception {
        return execute(IdnCollectParam.checkout(merchantOrderNo));
    }
}
