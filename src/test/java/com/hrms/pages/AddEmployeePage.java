package com.hrms.pages;

import com.hrms.framework.pages.BasePage;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Horilla "Add New Employee" form, step 1 (Personal Information):
 * https://hr.demo.horilla.com/employee/employee-view-new/
 *
 * All locators were taken from the live page during inspection.
 * Saving step 1 already creates the employee and opens /employee/employee-view-update/{id}/.
 */
public class AddEmployeePage extends BasePage {

    private static final String NEW_FORM_PATH = "/employee/employee-view-new/";
    private static final String SAVED_PATH = "/employee/employee-view-update/";

    private static final By FORM = By.id("employeeCreateForm");
    private static final By FIRST_NAME = By.id("id_employee_first_name");
    private static final By LAST_NAME = By.id("id_employee_last_name");
    private static final By EMAIL = By.id("id_email");
    private static final By PHONE = By.id("id_phone");
    private static final By SAVE_BUTTON = By.cssSelector("#employeeCreateForm button[type='submit']");
    // Green "New Employee Added." message. It fades out, so it is read straight after Save.
    private static final By SUCCESS_MESSAGE = By.cssSelector(".oh-alert-container");
    // Red server error under a field, e.g. "An Employee with this Email already exists ..."
    private static final By FIELD_ERROR = By.cssSelector("#employeeCreateForm .errorlist li");

    /**
     * True when the Add New Employee form is shown.
     * Called right after clicking Create (a page navigation), so it uses the normal
     * explicit-wait timeout instead of the 3-second quick check.
     */
    public boolean isLoaded() {
        return waits.isVisible(FORM);
    }

    public void enterFirstName(String firstName) {
        type(FIRST_NAME, firstName);
    }

    public void enterLastName(String lastName) {
        type(LAST_NAME, lastName);
    }

    public void enterEmail(String email) {
        type(EMAIL, email);
    }

    public void enterPhone(String phone) {
        type(PHONE, phone);
    }

    /**
     * Clicks Save & Continue and returns the message the user sees. It is one of:
     *   - the browser's validation message (the browser then refuses to submit),
     *   - the server's field error (e.g. duplicate email),
     *   - the success message "New Employee Added.".
     *
     * The browser message is read BEFORE clicking: an invalid field never gets submitted,
     * so the message is already known and nothing has to be waited for.
     */
    public String saveAndGetMessage() {
        String browserMessage = getBrowserValidationMessage();
        click(SAVE_BUTTON);
        if (!browserMessage.isEmpty()) {
            return browserMessage;
        }
        waits.waitForAnyVisible(SUCCESS_MESSAGE, FIELD_ERROR);
        // Duration.ZERO = check once, right now. A longer wait could let the success message fade.
        if (waits.isVisible(FIELD_ERROR, Duration.ZERO)) {
            return getText(FIELD_ERROR);
        }
        return getText(SUCCESS_MESSAGE);
    }

    /** True if the browser is still on the Add New Employee form (the browser blocked the submit). */
    public boolean isStillOnNewEmployeeForm() {
        return getCurrentUrl().contains(NEW_FORM_PATH) && isDisplayed(FORM);
    }

    /** Returns the id of the employee just saved, read from /employee/employee-view-update/{id}/. */
    public String getCreatedEmployeeId() {
        waits.waitForUrlContains(SAVED_PATH);
        String url = getCurrentUrl();
        String afterPath = url.substring(url.indexOf(SAVED_PATH) + SAVED_PATH.length());
        return afterPath.substring(0, afterPath.indexOf('/'));
    }

    /** First browser validation message on the form (First Name, then Email), or "" if both are valid. */
    private String getBrowserValidationMessage() {
        String firstNameMessage = getValidationMessage(FIRST_NAME);
        if (!firstNameMessage.isEmpty()) {
            return firstNameMessage;
        }
        return getValidationMessage(EMAIL);
    }
}
