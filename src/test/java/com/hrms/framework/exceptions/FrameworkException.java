package com.hrms.framework.exceptions;

/**
 * Unchecked exception for any framework-level failure, such as a missing
 * configuration key, an unsupported browser or an unreadable data file.
 *
 * Why unchecked: callers cannot recover from these problems mid-test, so forcing
 * every method to declare "throws" would only add noise. The message and the
 * original cause are kept so the failure is easy to diagnose in logs and reports.
 */
public class FrameworkException extends RuntimeException {

    /** Use when there is no underlying exception, for example a missing key. */
    public FrameworkException(String message) {
        super(message);
    }

    /** Use when wrapping another exception, so the original stack trace is kept. */
    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
