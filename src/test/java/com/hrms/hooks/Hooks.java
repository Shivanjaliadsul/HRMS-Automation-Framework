package com.hrms.hooks;

import com.hrms.framework.config.ConfigReader;
import com.hrms.framework.driver.BrowserType;
import com.hrms.framework.driver.DriverFactory;
import com.hrms.framework.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.SkipException;

/**
 * Code that Cucumber runs around every scenario.
 *
 * @Before    : start a fresh browser and open the Horilla URL.
 * @AfterStep : optional pause for visual debugging (step.delay.seconds, default 0 = off).
 * @After     : if the scenario failed, attach a screenshot to the report; then close the
 *              browser, unless keep.browser.open=true.
 *
 * A fresh browser per scenario means scenarios do not affect each other
 * (no leftover login session or open pages).
 */
public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    /**
     * Runs before the browser starts (order 0 comes before the default 10000).
     * Scenarios tagged @chrome-only check messages whose wording comes from Chrome itself,
     * so they are skipped (not failed) when another browser is configured.
     */
    @Before(value = "@chrome-only", order = 0)
    public void skipWhenNotChrome(Scenario scenario) {
        if (BrowserType.fromString(ConfigReader.getBrowser()) != BrowserType.CHROME) {
            throw new SkipException("'" + scenario.getName() + "' is Chrome-only: it checks Chrome's own "
                    + "validation message wording. Run it with -Dbrowser=chrome.");
        }
    }

    @Before
    public void startBrowser(Scenario scenario) {
        LOG.info("Starting scenario: {}", scenario.getName());
        BrowserType browser = BrowserType.fromString(ConfigReader.getBrowser());
        DriverManager.setDriver(DriverFactory.createDriver(browser));
        DriverManager.getDriver().get(ConfigReader.getBaseUrl());
    }

    /**
     * VISUAL DEBUGGING ONLY. Pauses after each step so a person can follow the test on screen.
     * It is off by default (0 seconds), so normal runs and CI are not slowed down.
     *
     * This is the only Thread.sleep() in the framework. It is never used to wait for the
     * application: all synchronisation is done with explicit waits in WaitUtils.
     */
    @AfterStep
    public void pauseForVisualDebugging() {
        int delaySeconds = ConfigReader.getStepDelaySeconds();
        if (delaySeconds <= 0) {
            return;
        }
        try {
            Thread.sleep(delaySeconds * 1000L);
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the test runner can still stop the thread.
            Thread.currentThread().interrupt();
        }
    }

    @After
    public void closeBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                attachScreenshot(scenario);
            }
        } finally {
            // finally: the browser is handled even if taking the screenshot fails
            LOG.info("Finished scenario: {} - {}", scenario.getName(), scenario.getStatus());
            if (ConfigReader.isKeepBrowserOpen()) {
                LOG.info("keep.browser.open=true: browser left open. Close it manually when done.");
            } else {
                DriverManager.quitDriver();
            }
        }
    }

    /**
     * Takes a screenshot of the browser and attaches it to the scenario.
     * The Extent adapter saves the attached image and shows it in the report.
     * A screenshot problem is only logged, so it never hides the real test failure.
     */
    private void attachScreenshot(Scenario scenario) {
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", scenario.getName());
            LOG.info("Screenshot attached for failed scenario: {}", scenario.getName());
        } catch (RuntimeException e) {
            LOG.warn("Could not take screenshot: {}", e.getMessage());
        }
    }
}
