package openapi

// RSA OpenAPI path prefix (replace /api/rsa with /api/sm for SM2/SM4).
const Prefix = "/api/rsa/openapi/v1"

const (
	BanksQuery             = Prefix + "/banks/query"
	AccountsQuery          = Prefix + "/accounts/query"
	BeneficiariesRequired  = Prefix + "/beneficiaries/required-details"
	BeneficiariesCreate    = Prefix + "/beneficiaries"
	BeneficiariesQuery     = Prefix + "/beneficiaries/query"
	BeneficiariesUpdate    = Prefix + "/beneficiaries/update"
	PayoutsQuote           = Prefix + "/payouts/quote"
	PayoutsCreate          = Prefix + "/payouts"
	PayoutsQuery           = Prefix + "/payouts/query"
	FilesUpload            = Prefix + "/files/upload"
)