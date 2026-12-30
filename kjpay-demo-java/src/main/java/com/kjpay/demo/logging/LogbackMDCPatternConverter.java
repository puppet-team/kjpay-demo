package com.kjpay.demo.logging;

import ch.qos.logback.classic.pattern.MDCConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

/** 为 tid 保留固定占位符，其他 MDC 字段沿用 Logback 的默认值解析。 */
public class LogbackMDCPatternConverter extends MDCConverter {

    private static final String CONVERT_KEY = "tid";

    @Override
    public String convert(ILoggingEvent event) {
        return CONVERT_KEY.equals(getKey()) ? convertTID(event) : super.convert(event);
    }

    public String convertTID(ILoggingEvent event) {
        return "N/A";
    }
}
