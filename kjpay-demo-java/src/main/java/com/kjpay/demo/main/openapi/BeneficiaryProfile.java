package com.kjpay.demo.main.openapi;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 创建和更新共用的企业收款人资料。示例使用虚构数据，请勿提交真实账号到代码仓库。 */
final class BeneficiaryProfile {
    private BeneficiaryProfile() {}

    /** 每次生成一份独立的完整资料，调用方可在发送前继续修改字段。 */
    static Map<String, Object> company() {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("beneficiaryType", 1);               // 1 收款人，2 付款人
        profile.put("beneficiaryEntityType", "company"); // 企业。个人请改用 individual 并补充姓名等字段
        profile.put("currency", "USD");                  // 收款币种
        profile.put("beneficiaryCountry", "US");         // 收款人所在国家
        profile.put("bankCountry", "US");                // 开户银行所在国家
        profile.put("name", "DEMO TRADING");             // 收款人名称
        profile.put("nameEn", "DEMO TRADING LTD");       // 英文名称
        profile.put("industry", "TECHNOLOGY");           // 所属行业
        profile.put("bankName", "Test Bank");            // 开户银行名称
        profile.put("bankAccountHolderName", "DEMO TRADING LTD"); // 银行账户户名
        profile.put("expectedMonthlyActivityValue", 1000); // 预计每月交易金额
        profile.put("expectedMonthlyActivityVolume", 10);  // 预计每月交易笔数
        profile.put("beneficiaryStateOrProvince", "CA");   // 州或省
        profile.put("beneficiaryCity", "Los Angeles");     // 城市
        profile.put("beneficiaryPostcode", "90001");       // 邮编

        // 根据必填字段查询结果填写银行明细。账号使用字符串保留前导零。
        // paymentType、routingCode 按银行返回值填写，保留渠道返回的空串。
        profile.put("bankDetails", List.of(
                Map.of("fieldName", "acct_number", "fieldValue", "0012345678", "paymentType", "regular"),
                Map.of("fieldName", "bank_code", "fieldValue", "ABC123", "paymentType", "regular", "routingCode", "")
        ));
        return profile;
    }
}
