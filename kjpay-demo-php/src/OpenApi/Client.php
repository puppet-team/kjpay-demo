<?php

declare(strict_types=1);

namespace Kjpay\Demo\OpenApi;

use Kjpay\Demo\Param\JsonParam;
use Kjpay\Demo\Transport\GatewayClient;

/** 商户 OpenAPI 全球付款 SDK 门面。 */
final class Client
{
    public function __construct(private readonly GatewayClient $client)
    {
    }

    public function banksQuery(string $beneficiaryEntityType, string $currency): string
    {
        return $this->post(Paths::BANKS_QUERY, JsonParam::of([
            'beneficiaryEntityType' => $beneficiaryEntityType,
            'currency' => $currency,
        ]));
    }

    public function accountsQuery(): string
    {
        return $this->post(Paths::ACCOUNTS_QUERY, JsonParam::empty());
    }

    public function beneficiariesRequiredDetails(
        string $beneficiaryEntityType,
        string $currency,
        string $beneficiaryCountry,
        string $bankCountry,
        ?string $bankId = null,
    ): string {
        $body = [
            'beneficiaryEntityType' => $beneficiaryEntityType,
            'currency' => $currency,
            'beneficiaryCountry' => $beneficiaryCountry,
            'bankCountry' => $bankCountry,
        ];
        if ($bankId !== null && $bankId !== '') {
            $body['bankId'] = $bankId;
        }

        return $this->post(Paths::BENEFICIARIES_REQUIRED, JsonParam::of($body));
    }

    /** @param array<string, mixed> $profile */
    public function beneficiariesCreate(array $profile): string
    {
        return $this->post(Paths::BENEFICIARIES_CREATE, JsonParam::of($profile));
    }

    public function beneficiariesQueryBySid(string $sid): string
    {
        return $this->post(Paths::BENEFICIARIES_QUERY, JsonParam::of(['sid' => $sid]));
    }

    public function beneficiariesQueryPage(int $page, int $size, ?string $beneficiaryType = null): string
    {
        $body = ['page' => $page, 'size' => $size];
        if ($beneficiaryType !== null && $beneficiaryType !== '') {
            if (!in_array($beneficiaryType, ['1', '2'], true)) {
                throw new \InvalidArgumentException('beneficiaryType 应为 1 或 2');
            }
            $body['beneficiaryType'] = (int) $beneficiaryType;
        }

        return $this->post(Paths::BENEFICIARIES_QUERY, JsonParam::of($body));
    }

    /** @param array<string, mixed> $profile */
    public function beneficiariesUpdate(string $sid, array $profile): string
    {
        return $this->post(Paths::BENEFICIARIES_UPDATE, JsonParam::of([
            'sid' => $sid,
            'profile' => $profile,
        ]));
    }

    /** @param array<string, mixed> $quoteReq */
    public function payoutsQuote(array $quoteReq): string
    {
        return $this->post(Paths::PAYOUTS_QUOTE, JsonParam::of($quoteReq));
    }

    /** @param array<string, mixed> $createReq */
    public function payoutsCreate(array $createReq): string
    {
        return $this->post(Paths::PAYOUTS_CREATE, JsonParam::of($createReq));
    }

    public function payoutsQueryByOrderNo(string $orderNo, bool $sync): string
    {
        return $this->post(Paths::PAYOUTS_QUERY, JsonParam::of([
            'orderNo' => $orderNo,
            'sync' => $sync,
        ]));
    }

    public function payoutsQueryPage(?string $status, int $page, int $size): string
    {
        $body = ['page' => $page, 'size' => $size];
        if ($status !== null && $status !== '') {
            $body['status'] = $status;
        }

        return $this->post(Paths::PAYOUTS_QUERY, JsonParam::of($body));
    }

    public function post(string $path, JsonParam $param): string
    {
        return $this->client->call($path, $param);
    }
}
