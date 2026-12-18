"""商户 OpenAPI 全球付款路径（RSA 前缀）。"""


class OpenApiPaths:
    PREFIX = "/api/rsa/openapi/v1"

    BANKS_QUERY = f"{PREFIX}/banks/query"
    ACCOUNTS_QUERY = f"{PREFIX}/accounts/query"
    BENEFICIARIES_REQUIRED = f"{PREFIX}/beneficiaries/required-details"
    BENEFICIARIES_CREATE = f"{PREFIX}/beneficiaries"
    BENEFICIARIES_QUERY = f"{PREFIX}/beneficiaries/query"
    BENEFICIARIES_UPDATE = f"{PREFIX}/beneficiaries/update"
    PAYOUTS_QUOTE = f"{PREFIX}/payouts/quote"
    PAYOUTS_CREATE = f"{PREFIX}/payouts"
    PAYOUTS_QUERY = f"{PREFIX}/payouts/query"
    FILES_UPLOAD = f"{PREFIX}/files/upload"