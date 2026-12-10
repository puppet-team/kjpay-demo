package com.kjpay.demo.param;

import com.kjpay.demo.crypto.EnvelopeCrypto;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务明文参数（参数模块）：信封 data 字段加密前的内容。
 *
 * <p>{@link #plainFields()} 的 key 即 OpenAPI 里的 IdnCollectPlain / IdnPayoutPlain / IdnQueryPlain 字段名。
 * 非必填字段可以直接放 null，{@link #plainJson()} 会剔除 null 与空串，避免把空字段发给服务端。</p>
 */
public interface BizParam {

    Map<String, Object> plainFields();

    default String plainJson() throws IOException {
        Map<String, Object> compact = new LinkedHashMap<>();
        plainFields().forEach((name, value) -> {
            if (value != null && !String.valueOf(value).isEmpty()) {
                compact.put(name, value);
            }
        });
        return EnvelopeCrypto.toJson(compact);
    }
}
