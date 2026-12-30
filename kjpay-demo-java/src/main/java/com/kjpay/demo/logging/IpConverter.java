package com.kjpay.demo.logging;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.net.InetAddress;
import java.net.UnknownHostException;

/** 输出日志所在主机的 IP，主机名无法解析时使用回环地址。 */
public class IpConverter extends ClassicConverter {

    @Override
    public String convert(ILoggingEvent event) {
        return getLocalHostIP();
    }

    private static String getLocalHostIP() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException ex) {
            return "127.0.0.1";
        }
    }
}
