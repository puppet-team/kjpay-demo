<?php

declare(strict_types=1);

namespace Kjpay\Demo\Param;

use Kjpay\Demo\Crypto\EnvelopeCrypto;

final class JsonParam
{
    /** @param array<string, mixed> $fields */
    private function __construct(private readonly array $fields)
    {
    }

    /** @param array<string, mixed> $fields */
    public static function of(array $fields): self
    {
        return new self($fields);
    }

    public static function empty(): self
    {
        return new self([]);
    }

    public function plainJson(): string
    {
        return EnvelopeCrypto::compactPlainJson($this->fields);
    }
}
