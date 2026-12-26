package com.hrms.framework.pages;

import com.hrms.framework.driver.DriverManager;
import com.hrms.framework.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Parent of every page object. It wraps common Selenium actions so that each one
 * waits for the right condition first and logs what it did.
 *
 * Page classes extend this and call these methods with their own locators. They never
 * call driver.findElement() directly, so waiting rules live in exactly one place.
 *
 * The driver is taken from DriverManager, so a page object always uses the browser of
 * the thread that created it. That keeps parallel runs isolated.
 *
 * This class defines no locators. Locators belong to the page classes.
 */
public abstract class BasePage {

    /** Short timeout for "is this present right now?" checks. */
    private static final Duration QUICK_CHECK = Duration.ofSeconds(3);

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils waits;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.waits = new WaitUtils(driver);
    }

    /** Waits until the element is clickable, then clicks it. */
    protected void click(By locator) {
        log.debug("Click {}", locator);
        waits.waitForClickable(locator).click();
    }

    /** Waits for the field to be visible, clears it, then types the text. */
    protected void type(By locator, String text) {
        log.debug("Type '{}' into {}", text, locator);
        enterText(locator, text);
    }

    /** Same as type(), but the value is not written to the log. Use for passwords. */
    protected void typeSecret(By locator, String secret) {
        log.debug("Type hidden value into {}", locator);
        enterText(locator, secret);
    }

    private void enterText(By locator, String text) {
        WebElement field = waits.waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /** Waits for the element to be visible and returns its visible text. */
    protected String getText(By locator) {
        return waits.waitForVisible(locator).getText().trim();
    }

    /** Waits for the element to be visible and returns the value of an attribute. */
    protected String getAttribute(By locator, String attribute) {
        return waits.waitForVisible(locator).getAttribute(attribute);
    }

    /** Returns the visible text of every element matching the locator. */
    protected List<String> getTexts(By locator) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : waits.waitForAllVisible(locator)) {
            texts.add(element.getText().trim());
        }
        return texts;
    }

    /**
     * True if the element becomes visible within a few seconds, otherwise false.
     * It does not throw, so it is safe to use in assertions about presence or absence.
     */
    protected boolean isDisplayed(By locator) {
        return waits.isVisible(locator, QUICK_CHECK);
    }

    /** Picks a dropdown option by its visible text. Works for standard HTML select elements. */
    protected void selectByVisibleText(By locator, String visibleText) {
        log.debug("Select '{}' in {}", visibleText, locator);
        new Select(waits.waitForVisible(locator)).selectByVisibleText(visibleText);
    }

    /**
     * Returns the browser's built-in validation message for a form field, or "" if the field
     * is valid. Example: "Please fill out this field." for an empty required field.
     * It reads the field's validationMessage property, so nothing has to be submitted.
     * The wording comes from the browser, so it can differ between Chrome and Edge.
     */
    protected String getValidationMessage(By locator) {
        String message = waits.waitForPresent(locator).getDomProperty("validationMessage");
        return message == null ? "" : message;
    }

    /** Scrolls the element into view. Needed before interacting with items below the fold. */
    protected void scrollIntoView(By locator) {
        WebElement element = waits.waitForPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    /** Waits until a loading indicator is gone. */
    protected void waitForInvisible(By locator) {
        waits.waitForInvisible(locator);
    }

    /** Waits until the document has finished loading. */
    protected void waitForPageLoad() {
        waits.waitForPageLoad();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
