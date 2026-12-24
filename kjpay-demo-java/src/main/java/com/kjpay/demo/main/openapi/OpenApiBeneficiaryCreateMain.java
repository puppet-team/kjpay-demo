package com.kjpay.demo.main.openapi;

import java.util.Map;

/** 创建企业收款人。成功后保存 data.sid，供查询、更新和出款使用。 */
public final class OpenApiBeneficiaryCreateMain {

    public static void main(String[] ignored) {
        // 在 BeneficiaryProfile.company() 中填写完整资料，创建时直接提交资料字段。
        Map<String, Object> profile = BeneficiaryProfile.company();

        DemoSupport.run(() -> DemoSupport.client().beneficiariesCreate(profile));
    }

    private OpenApiBeneficiaryCreateMain() {}
}
