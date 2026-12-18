<?php

declare(strict_types=1);

namespace Kjpay\Demo\OpenApi;

use Kjpay\Demo\Transport\GatewayClient;

/**
 * 商户 OpenAPI 全球付款 SDK 门面（JSON 信封接口）。
 */
final class OpenApiClient
{
    public function __construct(private readonly GatewayClient $client)
    {
    }

    public function banksQuery(string $beneficiaryEntityType, string $currency): string
    {
        return $this->client->callMap(OpenApiPaths::BANKS_QUERY, [
            'beneficiaryEntityType' => $beneficiaryEntityType,
            'currency' => $currency,
        ]);
    }

    public function accountsQuery(): string
    {
        return $this->client->callMap(OpenApiPaths::ACCOUNTS_QUERY, []);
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

        return $this->client->callMap(OpenApiPaths::BENEFICIARIES_REQUIRED, $body);
    }

    public function beneficiariesCreate(array $profile): string
    {
        return $this->client->callMap(OpenApiPaths::BENEFICIARIES_CREATE, $profile);
    }

    public function beneficiariesQueryBySid(string $sid): string
    {
        return $this->client->callMap(OpenApiPaths::BENEFICIARIES_QUERY, ['sid' => $sid]);
    }

    public function beneficiariesQueryPage(int $page, int $size, ?string $beneficiaryType = null): string
    {
        $body = ['page' => $page, 'size' => $size];
        if ($beneficiaryType !== null && $beneficiaryType !== '') {
            $body['beneficiaryType'] = $beneficiaryType;
        }

        return $this->client->callMap(OpenApiPaths::BENEFICIARIES_QUERY, $body);
    }

    public function beneficiariesUpdate(string $sid, array $profile): string
    {
        return $this->client->callMap(OpenApiPaths::BENEFICIARIES_UPDATE, [
            'sid' => $sid,
            'profile' => $profile,
        ]);
    }

    public function payoutsQuote(array $quoteReq): string
    {
        return $this->client->callMap(OpenApiPaths::PAYOUTS_QUOTE, $quoteReq);
    }

    public function payoutsCreate(array $createReq): string
    {
        return $this->client->callMap(OpenApiPaths::PAYOUTS_CREATE, $createReq);
    }

    public function payoutsQueryByOrderNo(string $orderNo, bool $sync): string
    {
        return $this->client->callMap(OpenApiPaths::PAYOUTS_QUERY, [
            'orderNo' => $orderNo,
            'sync' => $sync,
        ]);
    }

    public function payoutsQueryPage(?string $status, int $page, int $size): string
    {
        $body = ['page' => $page, 'size' => $size];
        if ($status !== null && $status !== '') {
            $body['status'] = $status;
        }

        return $this->client->callMap(OpenApiPaths::PAYOUTS_QUERY, $body);
    }

    public function post(string $path, array $fields): string
    {
        return $this->client->callMap($path, $fields);
    }
}