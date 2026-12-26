package com.hrms.framework.driver;

import com.hrms.framework.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Holds the WebDriver that belongs to the current thread.
 *
 * Why ThreadLocal: in parallel runs each scenario runs on its own thread. A plain
 * static WebDriver would be shared, so tests would click in each other's browsers.
 * ThreadLocal gives every thread a private slot.
 */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    /** Utility class: prevents instantiation. */
    private DriverManager() {
    }

    /** Stores the driver for the current thread. Called once per scenario, after creation. */
    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    /**
     * Returns the current thread's driver.
     *
     * @throws FrameworkException if no browser was started on this thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new FrameworkException("No WebDriver for thread '" + Thread.currentThread().getName()
                    + "'. Start a browser first.");
        }
        return driver;
    }

    /**
     * Closes the current thread's browser and clears the slot.
     * Safe to call when no browser is running.
     * remove() matters: TestNG reuses threads, so a stale driver would otherwise stay in the slot.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                LOG.warn("Browser did not close cleanly: {}", e.getMessage());
            } finally {
                DRIVER.remove();
            }
        }
    }
}
