package com.hrms.framework.config;

import com.hrms.framework.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads framework configuration from one place.
 *
 * Lookup order for every key (highest priority first):
 *   1. JVM system property, e.g. mvn test -Dbrowser=edge
 *   2. Environment variable, e.g. HRMS_USERNAME for key hrms.username
 *   3. secrets.properties (git-ignored, optional)
 *   4. config.properties (committed, required)
 *
 * This lets CI override values without editing files, and keeps credentials
 * out of Java code and out of git.
 *
 * Both files are loaded once, when the class is first used. Reads are then
 * safe from many threads because the Properties objects are never changed.
 */
public final class ConfigReader {

    private static final Logger LOG = LogManager.getLogger(ConfigReader.class);

    private static final Properties CONFIG = loadFile(FrameworkConstants.CONFIG_FILE, true);
    private static final Properties SECRETS = loadFile(FrameworkConstants.SECRETS_FILE, false);

    /** Utility class: prevents instantiation. */
    private ConfigReader() {
    }

    /**
     * Returns the value for a key, or throws if it is not defined anywhere.
     * Failing fast with a clear message is better than a NullPointerException later.
     */
    public static String get(String key) {
        String value = resolve(key);
        if (value == null || value.isBlank()) {
            throw new FrameworkException("Missing configuration value for key '" + key
                    + "'. Set it as a system property, an environment variable ("
                    + toEnvName(key) + "), or in " + FrameworkConstants.CONFIG_FILE
                    + " / " + FrameworkConstants.SECRETS_FILE + ".");
        }
        return value.trim();
    }

    /** Returns the value for a key, or the given default when it is not defined. */
    public static String get(String key, String defaultValue) {
        String value = resolve(key);
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    /** Returns a whole-number value, such as a timeout in seconds. */
    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new FrameworkException("Configuration key '" + key
                    + "' must be a whole number but was '" + value + "'.", e);
        }
    }

    /** Returns true or false, e.g. for the headless flag. Defaults to false if absent. */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key, "false"));
    }

    // Convenience getters. They keep key names out of the rest of the framework.

    public static String getBaseUrl() {
        return get(FrameworkConstants.KEY_BASE_URL);
    }

    public static String getBrowser() {
        return get(FrameworkConstants.KEY_BROWSER, "chrome");
    }

    public static boolean isHeadless() {
        return getBoolean(FrameworkConstants.KEY_HEADLESS);
    }

    public static int getExplicitWaitSeconds() {
        return getInt(FrameworkConstants.KEY_EXPLICIT_WAIT);
    }

    public static int getPageLoadTimeoutSeconds() {
        return getInt(FrameworkConstants.KEY_PAGE_LOAD_TIMEOUT);
    }

    /** Seconds to pause after each step for visual debugging. 0 means no pause. */
    public static int getStepDelaySeconds() {
        return getInt(FrameworkConstants.KEY_STEP_DELAY);
    }

    /** True if the browser should stay open after a scenario. False if not set. */
    public static boolean isKeepBrowserOpen() {
        return getBoolean(FrameworkConstants.KEY_KEEP_BROWSER_OPEN);
    }

    public static String getUsername() {
        return get(FrameworkConstants.KEY_USERNAME);
    }

    public static String getPassword() {
        return get(FrameworkConstants.KEY_PASSWORD);
    }

    /** Applies the lookup order described in the class comment. */
    private static String resolve(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(toEnvName(key));
        }
        if (value == null) {
            value = SECRETS.getProperty(key);
        }
        if (value == null) {
            value = CONFIG.getProperty(key);
        }
        return value;
    }

    /** Converts "hrms.username" to the environment variable name "HRMS_USERNAME". */
    private static String toEnvName(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    /**
     * Loads a properties file from the classpath.
     *
     * @param required if true, a missing file stops the run; if false, an empty
     *                 set is returned (secrets may come from environment variables instead)
     */
    private static Properties loadFile(String path, boolean required) {
        Properties properties = new Properties();
        try (InputStream stream = ConfigReader.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                if (required) {
                    throw new FrameworkException("Required configuration file not found on classpath: " + path);
                }
                LOG.info("Optional file '{}' not found. Using system properties and environment variables only.", path);
                return properties;
            }
            properties.load(stream);
            LOG.debug("Loaded configuration file '{}'", path);
        } catch (IOException e) {
            throw new FrameworkException("Could not read configuration file: " + path, e);
        }
        return properties;
    }
}
