package com.kjpay.demo.logging;

import ch.qos.logback.classic.pattern.MDCConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

/** 从日志事件快照读取 tid，异步落盘时不依赖写盘线程的 MDC。 */
public class LogbackMDCPatternConverter extends MDCConverter {

    private static final String CONVERT_KEY = "tid";

    @Override
    public String convert(ILoggingEvent event) {
        return CONVERT_KEY.equals(getKey()) ? convertTID(event) : super.convert(event);
    }

    public String convertTID(ILoggingEvent event) {
        String tid = super.convert(event);
        return tid == null || tid.isBlank() ? "N/A" : tid;
    }
}
