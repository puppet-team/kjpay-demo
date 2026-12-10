package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.transport.GatewayClient;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 启动类：报文调试工具，不封装具体业务接口。
 *
 * <pre>
 * java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.EnvelopeToolMain seal '{"merchantOrderNo":"M1"}'
 * java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.EnvelopeToolMain open  response.json
 * java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.EnvelopeToolMain raw   /api/rsa/idn/collect '{"...":"..."}'
 * </pre>
 *
 * seal 输出的信封可直接贴给 curl / Apifox；open 用商户私钥解响应信封并用平台公钥验签。
 */
public final class EnvelopeToolMain {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("用法: EnvelopeToolMain <seal|open|raw> <业务JSON|信封JSON或文件|path> [业务JSON]");
            System.exit(2);
        }
        String command = args[0];
        if ("raw".equals(command) && args.length < 3) {
            System.err.println("用法: EnvelopeToolMain raw <path> '<业务JSON>'");
            System.exit(2);
        }
        try {
            DemoConfig config = DemoConfig.load();
            EnvelopeCrypto crypto = config.newCrypto();
            switch (command) {
                case "seal" -> System.out.println(EnvelopeCrypto.toJson(crypto.seal(readPayload(args[1]))));
                case "open" -> System.out.println(crypto.openResponse(readPayload(args[1])));
                case "raw" -> System.out.println(new GatewayClient(config, crypto).call(args[1], readPayload(args[2])));
                default -> {
                    System.err.println("未知命令: " + command);
                    System.exit(2);
                }
            }
        } catch (Exception e) {
            System.err.println("执行失败: " + e.getMessage());
            System.exit(1);
        }
    }

    /** 参数既可以是 JSON 原文，也可以是 JSON 文件路径。 */
    private static String readPayload(String arg) throws Exception {
        Path file = Path.of(arg);
        return Files.exists(file) ? Files.readString(file) : arg;
    }

    private EnvelopeToolMain() {
    }
}
