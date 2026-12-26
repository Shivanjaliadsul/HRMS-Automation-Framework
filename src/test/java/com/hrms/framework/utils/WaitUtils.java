package com.hrms.framework.utils;

import com.hrms.framework.config.ConfigReader;
import com.hrms.framework.exceptions.FrameworkException;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * All explicit waits in one place.
 *
 * An explicit wait checks a condition (visible, clickable, gone) again and again until it is
 * true or the timeout runs out. Unlike Thread.sleep() it continues as soon as the condition is met.
 *
 * The timeout comes from configuration (timeout.explicit.seconds).
 *
 * If a wait times out, a FrameworkException is thrown that says what we were waiting for,
 * so a failed test clearly shows which element was the problem.
 */
public class WaitUtils {

    private final WebDriver driver;
    private final Duration timeout;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.timeout = Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds());
    }

    /** Waits until the element is on the page and displayed. Returns the element. */
    public WebElement waitForVisible(By locator) {
        try {
            return createWait(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw timeoutError("visibility of " + locator, e);
        }
    }

    /** Waits until the element is displayed and enabled, so a click will work. Returns the element. */
    public WebElement waitForClickable(By locator) {
        try {
            return createWait(timeout).until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            throw timeoutError("element to be clickable " + locator, e);
        }
    }

    /** Waits until the element exists on the page, even if it is hidden. Returns the element. */
    public WebElement waitForPresent(By locator) {
        try {
            return createWait(timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw timeoutError("presence of " + locator, e);
        }
    }

    /** Waits until matching elements are visible. Returns all of them. */
    public List<WebElement> waitForAllVisible(By locator) {
        try {
            return createWait(timeout).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
        } catch (TimeoutException e) {
            throw timeoutError("visibility of all elements " + locator, e);
        }
    }

    /** Waits until the element is gone or hidden, for example a loading spinner. */
    public void waitForInvisible(By locator) {
        try {
            createWait(timeout).until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw timeoutError("invisibility of " + locator, e);
        }
    }

    /**
     * Waits until at least one of two elements is visible. Use it when an action can end in
     * two ways, e.g. after Save either a success message or an error message appears.
     */
    public void waitForAnyVisible(By first, By second) {
        try {
            createWait(timeout).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(first),
                    ExpectedConditions.visibilityOfElementLocated(second)));
        } catch (TimeoutException e) {
            throw timeoutError("visibility of " + first + " or " + second, e);
        }
    }

    /**
     * Waits until an element found earlier is removed from the page. Use it after an action that
     * redraws part of the page in place (Horilla uses HTMX), to know the new content has arrived.
     */
    public void waitForStale(WebElement oldElement) {
        try {
            createWait(timeout).until(ExpectedConditions.stalenessOf(oldElement));
        } catch (TimeoutException e) {
            throw timeoutError("the old content to be replaced", e);
        }
    }

    /** Waits until the page URL contains the given text, for example after login. */
    public void waitForUrlContains(String text) {
        try {
            createWait(timeout).until(ExpectedConditions.urlContains(text));
        } catch (TimeoutException e) {
            throw timeoutError("URL to contain '" + text + "'", e);
        }
    }

    /**
     * Waits until the browser has finished loading the page.
     * The JavaScript returns true when loading is complete; the wait repeats it until then.
     */
    public void waitForPageLoad() {
        try {
            createWait(timeout).until(ExpectedConditions.jsReturnsValue(
                    "return document.readyState === 'complete';"));
        } catch (TimeoutException e) {
            throw timeoutError("page load to complete", e);
        }
    }

    /**
     * Returns true if the element becomes visible within the given time, otherwise false.
     * It never throws, so it is safe to use when checking that something is NOT shown.
     */
    public boolean isVisible(By locator, Duration maxWait) {
        try {
            createWait(maxWait).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Same as isVisible(locator, maxWait) but uses the normal explicit-wait timeout from
     * configuration. Use it to check that a page has loaded after a navigation.
     */
    public boolean isVisible(By locator) {
        return isVisible(locator, timeout);
    }

    /**
     * Creates a wait with the given timeout.
     * StaleElementReferenceException is ignored while waiting, because Horilla can replace
     * part of a page; the wait then simply finds the element again.
     */
    private WebDriverWait createWait(Duration maxWait) {
        WebDriverWait wait = new WebDriverWait(driver, maxWait);
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    /** Builds the error thrown when a wait times out. */
    private FrameworkException timeoutError(String waitingFor, TimeoutException cause) {
        return new FrameworkException("Timed out after " + timeout.toSeconds()
                + "s waiting for " + waitingFor, cause);
    }
}
