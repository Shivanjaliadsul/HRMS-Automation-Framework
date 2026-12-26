package com.hrms.pages;

import com.hrms.framework.pages.BasePage;
import org.openqa.selenium.By;

import java.time.Duration;

/**
 * Horilla employee profile: https://hr.demo.horilla.com/employee/employee-view/{id}/
 *
 * Verified during inspection: the profile shows the full name, email and phone as plain text.
 */
public class EmployeeProfilePage extends BasePage {

    private static final String PROFILE_PATH = "/employee/employee-view/";
    // The profile content can appear a moment after the URL changes.
    private static final Duration TEXT_WAIT = Duration.ofSeconds(10);

    /** Waits until the profile of this employee id is open. Fails with a clear message if not. */
    public void waitUntilOpen(String employeeId) {
        waits.waitForUrlContains(PROFILE_PATH + employeeId + "/");
    }

    /** True if the text is shown on the profile. */
    public boolean isTextShown(String text) {
        By textOnPage = By.xpath("//*[contains(normalize-space(text()),'" + text + "')]");
        return waits.isVisible(textOnPage, TEXT_WAIT);
    }
}
