package com.hrms.pages;

import com.hrms.framework.pages.BasePage;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Horilla HR login page: https://hr.demo.horilla.com/login/
 *
 * All locators were taken from the live page during inspection.
 * Note: the demo pre-fills both fields with a value, so BasePage.type() clears them first.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_FIELD = By.id("username");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By SIGN_IN_BUTTON = By.cssSelector("button[type='submit']");
    // Red alert shown after a failed login. It fades out after a few seconds,
    // so it is read straight after the explicit wait finds it.
    private static final By ERROR_ALERT = By.cssSelector(".oh-alert--danger");
    // How long to wait for the error alert after Sign In (the page reloads first).
    private static final Duration ERROR_WAIT = Duration.ofSeconds(5);

    /** True when the browser is on the login page and the username field is visible. */
    public boolean isLoaded() {
        return isDisplayed(USERNAME_FIELD) && getCurrentUrl().contains("/login/");
    }

    /** Enters the username and password and clicks Sign In. */
    public void login(String username, String password) {
        type(USERNAME_FIELD, username);
        typeSecret(PASSWORD_FIELD, password);
        click(SIGN_IN_BUTTON);
    }

    /**
     * Returns the error alert text if it appears within a few seconds, otherwise "".
     * Call it straight after login(): the alert fades out, so reading it later can miss it.
     * "" is a valid result: Horilla shows no message when both fields are empty.
     */
    public String getErrorMessageIfShown() {
        if (waits.isVisible(ERROR_ALERT, ERROR_WAIT)) {
            return getText(ERROR_ALERT);
        }
        return "";
    }
}
