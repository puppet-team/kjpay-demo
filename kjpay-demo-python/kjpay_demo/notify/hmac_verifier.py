"""出款终态通知验签：HMAC-SHA256(timestamp + \"\\n\" + body)。"""

from __future__ import annotations

import hmac
import hashlib


class NotifyHmacVerifier:
    HEADER_TIMESTAMP = "X-Kjpay-Notify-Timestamp"
    HEADER_SIGN = "X-Kjpay-Notify-Sign"
    HEADER_MERCHANT_NO = "X-Kjpay-Merchant-No"
    HEADER_BIZ_TYPE = "X-Kjpay-Notify-Biz-Type"
    HEADER_BIZ_KEY = "X-Kjpay-Notify-Biz-Key"

    @staticmethod
    def verify(
        notify_secret: str, timestamp: str, body: str, sign_hex: str
    ) -> bool:
        if not all([notify_secret, timestamp, body, sign_hex]):
            return False
        try:
            expected = NotifyHmacVerifier.hmac_sha256_hex(
                notify_secret, f"{timestamp}\n{body}"
            )
            return hmac.compare_digest(expected, sign_hex.strip().lower())
        except Exception:
            return False

    @staticmethod
    def hmac_sha256_hex(secret: str, content: str) -> str:
        raw = hmac.new(
            secret.encode("utf-8"),
            content.encode("utf-8"),
            hashlib.sha256,
        ).digest()
        return raw.hex()