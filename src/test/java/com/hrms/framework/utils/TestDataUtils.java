package com.hrms.framework.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Small helpers for building test data.
 *
 * The Horilla demo is shared, so every record a test creates needs a value nobody else uses.
 * A timestamp down to the second is enough because scenarios run one after another.
 */
public final class TestDataUtils {

    private static final DateTimeFormatter SUFFIX_FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    /** Utility class: prevents instantiation. */
    private TestDataUtils() {
    }

    /** Returns the current date and time as digits, e.g. "261226183005" (yyMMddHHmmss). */
    public static String uniqueSuffix() {
        return LocalDateTime.now().format(SUFFIX_FORMAT);
    }
}
