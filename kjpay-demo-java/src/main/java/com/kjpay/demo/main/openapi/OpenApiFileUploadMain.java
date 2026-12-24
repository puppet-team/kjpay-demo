package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiFileUploadApi;

import java.nio.file.Path;

/** 上传交易证明，返回的 data.fileName 可作为出款下单的 tradePic。 */
public final class OpenApiFileUploadMain {

    public static void main(String[] ignored) {
        // 相对路径以程序工作目录为准，也可改成待上传文件的绝对路径。
        Path file = Path.of("proof.pdf");

        // 文件使用 multipart 表单提交，SDK 在请求头中完成签名。
        DemoSupport.run(() -> new OpenApiFileUploadApi(DemoConfig.load()).upload(file));
    }

    private OpenApiFileUploadMain() {}
}
