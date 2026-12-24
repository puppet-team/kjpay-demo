package com.kjpay.demo.method.openapi;

/** 商户 OpenAPI 全球付款路径（RSA 前缀）。SM 路径将 `/api/rsa` 换为 `/api/sm`。 */
public final class OpenApiPaths {

    public static final String PREFIX = "/api/rsa/openapi/v1";

    public static final String BANKS_QUERY = PREFIX + "/banks/query";
    public static final String ACCOUNTS_QUERY = PREFIX + "/accounts/query";
    public static final String BENEFICIARIES_REQUIRED = PREFIX + "/beneficiaries/required-details";
    public static final String BENEFICIARIES_CREATE = PREFIX + "/beneficiaries";
    public static final String BENEFICIARIES_QUERY = PREFIX + "/beneficiaries/query";
    public static final String BENEFICIARIES_UPDATE = PREFIX + "/beneficiaries/update";
    public static final String PAYOUTS_QUOTE = PREFIX + "/payouts/quote";
    public static final String PAYOUTS_CREATE = PREFIX + "/payouts";
    public static final String PAYOUTS_QUERY = PREFIX + "/payouts/query";
    public static final String FILES_UPLOAD = PREFIX + "/files/upload";

    private OpenApiPaths() {
    }
}
