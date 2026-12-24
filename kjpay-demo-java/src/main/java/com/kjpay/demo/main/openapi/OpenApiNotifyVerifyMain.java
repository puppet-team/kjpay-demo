package com.kjpay.demo.main.openapi;

import com.kjpay.demo.notify.NotifyHmacVerifier;

/** 本地校验出款通知签名，示例使用虚构密钥和配套签名，不发起网络请求。 */
public final class OpenApiNotifyVerifyMain {

    public static void main(String[] ignored) {
        // 实际接入时从安全配置读取商户通知密钥，切勿将真实密钥写进源码。
        String notifySecret = "demo-notify-secret";
        String timestamp = "1735286400000"; // 请求头 X-Kjpay-Notify-Timestamp 原值
        String body = "{\"orderNo\":\"P1\",\"status\":\"COMPLETED\"}"; // 保留通知原文及空白字符
        // 请求头 X-Kjpay-Notify-Sign 原值，不能用本地计算结果代替收到的签名。
        String signHex = "01ea7d82dd3dd355302840e2608a6f03b679017f3cf88e3dfabda8fd8b5e8339";

        boolean ok = NotifyHmacVerifier.verify(notifySecret, timestamp, body, signHex);
        System.out.println(ok ? "验签通过" : "验签失败");
        if (!ok) {
            System.exit(1);
        }
    }

    private OpenApiNotifyVerifyMain() {}
}
