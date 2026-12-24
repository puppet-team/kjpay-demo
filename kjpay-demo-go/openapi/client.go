package openapi

import (
	"fmt"
	"strconv"

	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/crypto"
	"github.com/puppet-team/kjpay-demo/kjpay-demo-go/transport"
)

// Client is the OpenAPI global payout SDK facade.
type Client struct {
	gw *transport.GatewayClient
}

// NewClient wraps a GatewayClient.
func NewClient(gw *transport.GatewayClient) *Client {
	return &Client{gw: gw}
}

func (c *Client) post(path string, fields map[string]interface{}) (string, error) {
	plain, err := crypto.CompactPlainJSON(fields)
	if err != nil {
		return "", err
	}
	return c.gw.Call(path, plain)
}

// BanksQuery queries supported banks.
func (c *Client) BanksQuery(beneficiaryEntityType, currency string) (string, error) {
	return c.post(BanksQuery, map[string]interface{}{
		"beneficiaryEntityType": beneficiaryEntityType,
		"currency":              currency,
	})
}

// AccountsQuery lists merchant accounts.
func (c *Client) AccountsQuery() (string, error) {
	return c.post(AccountsQuery, map[string]interface{}{})
}

// BeneficiariesRequiredDetails fetches required beneficiary fields.
func (c *Client) BeneficiariesRequiredDetails(beneficiaryEntityType, currency, beneficiaryCountry, bankCountry, bankID string) (string, error) {
	fields := map[string]interface{}{
		"beneficiaryEntityType": beneficiaryEntityType,
		"currency":              currency,
		"beneficiaryCountry":    beneficiaryCountry,
		"bankCountry":           bankCountry,
	}
	if bankID != "" {
		fields["bankId"] = bankID
	}
	return c.post(BeneficiariesRequired, fields)
}

// BeneficiariesCreate creates a beneficiary profile.
func (c *Client) BeneficiariesCreate(profile map[string]interface{}) (string, error) {
	return c.post(BeneficiariesCreate, profile)
}

// BeneficiariesQueryBySid loads one beneficiary by sid.
func (c *Client) BeneficiariesQueryBySid(sid string) (string, error) {
	return c.post(BeneficiariesQuery, map[string]interface{}{"sid": sid})
}

// BeneficiariesQueryPage pages beneficiaries.
func (c *Client) BeneficiariesQueryPage(page, size int, beneficiaryType string) (string, error) {
	fields := map[string]interface{}{
		"page": page,
		"size": size,
	}
	if beneficiaryType != "" {
		if beneficiaryType != "1" && beneficiaryType != "2" {
			return "", fmt.Errorf("beneficiaryType 应为 1 或 2")
		}
		fields["beneficiaryType"], _ = strconv.Atoi(beneficiaryType)
	}
	return c.post(BeneficiariesQuery, fields)
}

// BeneficiariesUpdate updates a beneficiary.
func (c *Client) BeneficiariesUpdate(sid string, profile map[string]interface{}) (string, error) {
	return c.post(BeneficiariesUpdate, map[string]interface{}{
		"sid":     sid,
		"profile": profile,
	})
}

// PayoutsQuote requests a payout quote.
func (c *Client) PayoutsQuote(quoteReq map[string]interface{}) (string, error) {
	return c.post(PayoutsQuote, quoteReq)
}

// PayoutsCreate submits a payout order.
func (c *Client) PayoutsCreate(createReq map[string]interface{}) (string, error) {
	return c.post(PayoutsCreate, createReq)
}

// PayoutsQueryByOrderNo queries payout by order number.
func (c *Client) PayoutsQueryByOrderNo(orderNo string, sync bool) (string, error) {
	return c.post(PayoutsQuery, map[string]interface{}{
		"orderNo": orderNo,
		"sync":    sync,
	})
}

// PayoutsQueryPage pages payout orders.
func (c *Client) PayoutsQueryPage(status string, page, size int) (string, error) {
	fields := map[string]interface{}{
		"page": page,
		"size": size,
	}
	if status != "" {
		fields["status"] = status
	}
	return c.post(PayoutsQuery, fields)
}

// Post calls an arbitrary OpenAPI path with business fields.
func (c *Client) Post(path string, fields map[string]interface{}) (string, error) {
	return c.post(path, fields)
}
