package com.kjpay.demo.method.openapi;

import com.kjpay.demo.param.BizParam;
import com.kjpay.demo.param.JsonParam;
import com.kjpay.demo.transport.GatewayClient;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 商户 OpenAPI 全球付款 SDK 门面：九个 JSON 接口 + 统一入口。
 * 文件上传见 {@link OpenApiFileUploadApi}。
 */
public final class OpenApiClient {

    private final GatewayClient client;

    public OpenApiClient(GatewayClient client) {
        this.client = client;
    }

    public String banksQuery(String beneficiaryEntityType, String currency) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("beneficiaryEntityType", beneficiaryEntityType);
        body.put("currency", currency);
        return post(OpenApiPaths.BANKS_QUERY, JsonParam.of(body));
    }

    public String accountsQuery() throws Exception {
        return post(OpenApiPaths.ACCOUNTS_QUERY, JsonParam.empty());
    }

    public String beneficiariesRequiredDetails(String beneficiaryEntityType, String currency,
                                               String beneficiaryCountry, String bankCountry,
                                               String bankId) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("beneficiaryEntityType", beneficiaryEntityType);
        body.put("currency", currency);
        body.put("beneficiaryCountry", beneficiaryCountry);
        body.put("bankCountry", bankCountry);
        if (bankId != null && !bankId.isBlank()) {
            body.put("bankId", bankId);
        }
        return post(OpenApiPaths.BENEFICIARIES_REQUIRED, JsonParam.of(body));
    }

    public String beneficiariesCreate(Map<String, Object> profile) throws Exception {
        return post(OpenApiPaths.BENEFICIARIES_CREATE, JsonParam.of(profile));
    }

    public String beneficiariesQueryBySid(String sid) throws Exception {
        return post(OpenApiPaths.BENEFICIARIES_QUERY, JsonParam.of(Map.of("sid", sid)));
    }

    public String beneficiariesQueryPage(int page, int size, String beneficiaryType) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", page);
        body.put("size", size);
        if (beneficiaryType != null && !beneficiaryType.isBlank()) {
            if (!"1".equals(beneficiaryType) && !"2".equals(beneficiaryType)) {
                throw new IllegalArgumentException("beneficiaryType 应为 1 或 2");
            }
            body.put("beneficiaryType", Integer.parseInt(beneficiaryType));
        }
        return post(OpenApiPaths.BENEFICIARIES_QUERY, JsonParam.of(body));
    }

    public String beneficiariesUpdate(String sid, Map<String, Object> profile) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("sid", sid);
        body.put("profile", profile);
        return post(OpenApiPaths.BENEFICIARIES_UPDATE, JsonParam.of(body));
    }

    public String payoutsQuote(Map<String, Object> quoteReq) throws Exception {
        return post(OpenApiPaths.PAYOUTS_QUOTE, JsonParam.of(quoteReq));
    }

    public String payoutsCreate(Map<String, Object> createReq) throws Exception {
        return post(OpenApiPaths.PAYOUTS_CREATE, JsonParam.of(createReq));
    }

    public String payoutsQueryByOrderNo(String orderNo, boolean sync) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderNo", orderNo);
        body.put("sync", sync);
        return post(OpenApiPaths.PAYOUTS_QUERY, JsonParam.of(body));
    }

    public String payoutsQueryPage(String status, int page, int size) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        if (status != null && !status.isBlank()) {
            body.put("status", status);
        }
        body.put("page", page);
        body.put("size", size);
        return post(OpenApiPaths.PAYOUTS_QUERY, JsonParam.of(body));
    }

    public String post(String path, BizParam param) throws Exception {
        return client.call(path, param);
    }
}
