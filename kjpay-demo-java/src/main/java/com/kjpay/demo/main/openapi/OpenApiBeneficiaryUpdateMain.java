package com.kjpay.demo.main.openapi;

import java.util.Map;

/** 按 sid 更新收款人。更新必须提交完整资料。 */
public final class OpenApiBeneficiaryUpdateMain {

    public static void main(String[] ignored) {
        String sid = "B1"; // 替换为创建收款人返回的 data.sid

        // 先在共用模板中填入该收款人的完整档案，再修改本次需要更新的字段。
        // 详情接口返回的是脱敏账号，不能直接代替原始账号。
        Map<String, Object> profile = BeneficiaryProfile.company();
        profile.put("expectedMonthlyActivityVolume", 20); // 本次将预计每月交易笔数改为 20

        // SDK 会自动把资料放在 profile 字段下，并在同一层传入 sid。
        DemoSupport.run(() -> DemoSupport.client().beneficiariesUpdate(sid, profile));
    }

    private OpenApiBeneficiaryUpdateMain() {}
}
