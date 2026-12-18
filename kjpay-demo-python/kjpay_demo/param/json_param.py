"""通用 JSON 业务明文参数。"""

from __future__ import annotations

import json
from typing import Any, Mapping, Optional


class JsonParam:
    def __init__(self, fields: Optional[Mapping[str, Any]] = None) -> None:
        self._fields = dict(fields or {})

    @classmethod
    def of(cls, fields: Mapping[str, Any]) -> "JsonParam":
        return cls(fields)

    @classmethod
    def empty(cls) -> "JsonParam":
        return cls({})

    def plain_json(self) -> str:
        compact: dict[str, Any] = {}
        for name, value in self._fields.items():
            if value is None:
                continue
            if isinstance(value, str) and not value:
                continue
            compact[name] = value
        return json.dumps(compact, ensure_ascii=False, separators=(",", ":"))