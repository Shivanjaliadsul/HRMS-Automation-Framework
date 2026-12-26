package com.hrms.framework.config;

/**
 * Central place for names that are used in more than one class: configuration
 * file names and configuration keys. Using constants instead of repeating
 * string literals avoids typos and makes a rename a one-line change.
 *
 * This class holds only NAMES, never values such as URLs or credentials.
 * Values live in the properties files.
 */
public final class FrameworkConstants {

    // Files are looked up on the classpath (src/test/resources/config).
    public static final String CONFIG_FILE = "config/config.properties";
    public static final String SECRETS_FILE = "config/secrets.properties";

    // Keys in config.properties
    public static final String KEY_BASE_URL = "base.url";
    public static final String KEY_BROWSER = "browser";
    public static final String KEY_HEADLESS = "headless";
    public static final String KEY_EXPLICIT_WAIT = "timeout.explicit.seconds";
    public static final String KEY_PAGE_LOAD_TIMEOUT = "timeout.pageload.seconds";
    public static final String KEY_STEP_DELAY = "step.delay.seconds";
    public static final String KEY_KEEP_BROWSER_OPEN = "keep.browser.open";

    // Keys in secrets.properties
    public static final String KEY_USERNAME = "hrms.username";
    public static final String KEY_PASSWORD = "hrms.password";

    /** Utility class: prevents instantiation. */
    private FrameworkConstants() {
    }
}
