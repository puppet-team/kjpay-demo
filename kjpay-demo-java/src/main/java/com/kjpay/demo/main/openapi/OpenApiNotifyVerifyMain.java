package com.kjpay.demo.main.openapi;

import com.kjpay.demo.notify.NotifyHmacVerifier;

/**
 * 启动类：本地校验出款通知签名（不发起 HTTP）。
 * <pre>java -cp jar ...OpenApiNotifyVerifyMain &lt;secret&gt; &lt;timestamp&gt; '&lt;bodyJson&gt;' &lt;signHex&gt;</pre>
 */
public final class OpenApiNotifyVerifyMain {

    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("用法: OpenApiNotifyVerifyMain <notifySecret> <timestamp> <bodyJson> <signHex>");
            System.exit(2);
        }
        boolean ok = NotifyHmacVerifier.verify(args[0], args[1], args[2], args[3]);
        System.out.println(ok ? "验签通过" : "验签失败");
        if (!ok) {
            System.exit(1);
        }
    }

    private OpenApiNotifyVerifyMain() {
    }
}
