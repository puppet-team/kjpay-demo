"""商户 OpenAPI 全球付款 SDK 门面。"""

from __future__ import annotations

from typing import Any, Mapping, Optional

from kjpay_demo.openapi.paths import OpenApiPaths
from kjpay_demo.param.json_param import JsonParam
from kjpay_demo.transport.gateway_client import GatewayClient


class OpenApiClient:
    def __init__(self, client: GatewayClient) -> None:
        self._client = client

    def banks_query(self, beneficiary_entity_type: str, currency: str) -> str:
        body = {
            "beneficiaryEntityType": beneficiary_entity_type,
            "currency": currency,
        }
        return self.post(OpenApiPaths.BANKS_QUERY, JsonParam.of(body))

    def accounts_query(self) -> str:
        return self.post(OpenApiPaths.ACCOUNTS_QUERY, JsonParam.empty())

    def beneficiaries_required_details(
        self,
        beneficiary_entity_type: str,
        currency: str,
        beneficiary_country: str,
        bank_country: str,
        bank_id: Optional[str] = None,
    ) -> str:
        body: dict[str, Any] = {
            "beneficiaryEntityType": beneficiary_entity_type,
            "currency": currency,
            "beneficiaryCountry": beneficiary_country,
            "bankCountry": bank_country,
        }
        if bank_id:
            body["bankId"] = bank_id
        return self.post(OpenApiPaths.BENEFICIARIES_REQUIRED, JsonParam.of(body))

    def beneficiaries_create(self, profile: Mapping[str, Any]) -> str:
        return self.post(OpenApiPaths.BENEFICIARIES_CREATE, JsonParam.of(profile))

    def beneficiaries_query_by_sid(self, sid: str) -> str:
        return self.post(
            OpenApiPaths.BENEFICIARIES_QUERY, JsonParam.of({"sid": sid})
        )

    def beneficiaries_query_page(
        self, page: int, size: int, beneficiary_type: Optional[str] = None
    ) -> str:
        body: dict[str, Any] = {"page": page, "size": size}
        if beneficiary_type:
            if beneficiary_type not in ("1", "2"):
                raise ValueError("beneficiaryType 应为 1 或 2")
            body["beneficiaryType"] = int(beneficiary_type)
        return self.post(OpenApiPaths.BENEFICIARIES_QUERY, JsonParam.of(body))

    def beneficiaries_update(self, sid: str, profile: Mapping[str, Any]) -> str:
        body = {"sid": sid, "profile": dict(profile)}
        return self.post(OpenApiPaths.BENEFICIARIES_UPDATE, JsonParam.of(body))

    def payouts_quote(self, quote_req: Mapping[str, Any]) -> str:
        return self.post(OpenApiPaths.PAYOUTS_QUOTE, JsonParam.of(quote_req))

    def payouts_create(self, create_req: Mapping[str, Any]) -> str:
        return self.post(OpenApiPaths.PAYOUTS_CREATE, JsonParam.of(create_req))

    def payouts_query_by_order_no(self, order_no: str, sync: bool) -> str:
        body = {"orderNo": order_no, "sync": sync}
        return self.post(OpenApiPaths.PAYOUTS_QUERY, JsonParam.of(body))

    def payouts_query_page(
        self, status: Optional[str], page: int, size: int
    ) -> str:
        body: dict[str, Any] = {"page": page, "size": size}
        if status:
            body["status"] = status
        return self.post(OpenApiPaths.PAYOUTS_QUERY, JsonParam.of(body))

    def post(self, path: str, param: JsonParam) -> str:
        return self._client.call(path, param)