<?php

declare(strict_types=1);

namespace Kjpay\Demo\OpenApi;

/** 商户 OpenAPI 全球付款路径（RSA 前缀）。 */
final class Paths
{
    public const PREFIX = '/api/rsa/openapi/v1';

    public const BANKS_QUERY = self::PREFIX . '/banks/query';
    public const ACCOUNTS_QUERY = self::PREFIX . '/accounts/query';
    public const BENEFICIARIES_REQUIRED = self::PREFIX . '/beneficiaries/required-details';
    public const BENEFICIARIES_CREATE = self::PREFIX . '/beneficiaries';
    public const BENEFICIARIES_QUERY = self::PREFIX . '/beneficiaries/query';
    public const BENEFICIARIES_UPDATE = self::PREFIX . '/beneficiaries/update';
    public const PAYOUTS_QUOTE = self::PREFIX . '/payouts/quote';
    public const PAYOUTS_CREATE = self::PREFIX . '/payouts';
    public const PAYOUTS_QUERY = self::PREFIX . '/payouts/query';
    public const FILES_UPLOAD = self::PREFIX . '/files/upload';

    private function __construct()
    {
    }
}
