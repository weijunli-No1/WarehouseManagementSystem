package com.warehouse.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderNoUtil {
    private static final AtomicInteger seq = new AtomicInteger(0);

    public static String generate(String prefix) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int s = seq.incrementAndGet() % 1000;
        return prefix + ts + String.format("%03d", s);
    }
}
