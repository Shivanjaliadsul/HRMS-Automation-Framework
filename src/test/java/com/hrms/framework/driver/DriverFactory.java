package com.hrms.framework.driver;

import com.hrms.framework.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;

/**
 * Creates configured WebDriver instances. It only BUILDS a browser.
 * Storing the browser for the current thread is the job of DriverManager.
 *
 * Driver binaries (chromedriver, msedgedriver) are downloaded automatically by
 * Selenium Manager, which is part of Selenium 4. No driver path is needed.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    /** Utility class: prevents instantiation. */
    private DriverFactory() {
    }

    /**
     * Builds a new browser of the given type using the headless and timeout settings
     * from configuration.
     */
    public static WebDriver createDriver(BrowserType browserType) {
        boolean headless = ConfigReader.isHeadless();
        LOG.info("Starting {} (headless={})", browserType, headless);

        WebDriver driver;
        if (browserType == BrowserType.EDGE) {
            driver = new EdgeDriver(edgeOptions(headless));
        } else {
            driver = new ChromeDriver(chromeOptions(headless));
        }

        // Only the page load timeout is set here. The implicit wait stays at its default of 0,
        // because mixing implicit and explicit waits gives unpredictable delays.
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeoutSeconds()));
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            // A headless browser has no window to maximize, so the size is set explicitly.
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return options;
    }
}
