package com.kjpay.demo.logging;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

/** 每条请求链路使用一个 32 位十六进制 ID，独立于渠道每次调用的 traceId。 */
public final class Tid implements AutoCloseable {

    public static final String HEADER = "X-Tid";
    public static final String KEY = "tid";

    private static final Pattern FORMAT = Pattern.compile("[0-9a-fA-F]{32}");
    private final String previous;

    private Tid(String value) {
        previous = MDC.get(KEY);
        MDC.put(KEY, value);
    }

    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** 外部输入只允许固定长度的十六进制串进入日志。 */
    public static String resolve(String incoming) {
        return incoming != null && FORMAT.matcher(incoming).matches() ? incoming : generate();
    }

    /** 在当前线程绑定 tid，关闭时只恢复此字段，保留其他 MDC 数据。 */
    public static Tid open(String incoming) {
        return new Tid(resolve(incoming));
    }

    @Override
    public void close() {
        if (previous == null) {
            MDC.remove(KEY);
        } else {
            MDC.put(KEY, previous);
        }
    }
}
