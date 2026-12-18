package com.kjpay.demo.param;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** 通用 JSON 业务参数：任意 OpenAPI 明文字段。 */
public final class JsonParam implements BizParam {

    private final Map<String, Object> fields;

    public JsonParam(Map<String, Object> fields) {
        this.fields = fields == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(fields));
    }

    public static JsonParam of(Map<String, Object> fields) {
        return new JsonParam(fields);
    }

    public static JsonParam empty() {
        return new JsonParam(Map.of());
    }

    @Override
    public Map<String, Object> plainFields() {
        return fields;
    }
}
