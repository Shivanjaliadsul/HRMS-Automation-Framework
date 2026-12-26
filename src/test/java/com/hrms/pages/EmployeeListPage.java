package com.hrms.pages;

import com.hrms.framework.config.ConfigReader;
import com.hrms.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Horilla employee list: https://hr.demo.horilla.com/employee/employee-view/
 *
 * All locators were taken from the live page during inspection.
 * Typing in the search box redraws the list in place (HTMX, no page reload). searchFor()
 * therefore waits until the old rows are replaced before anyone reads the results.
 */
public class EmployeeListPage extends BasePage {

    private static final String LIST_PATH = "employee/employee-view/";
    private static final By SEARCH_BOX = By.name("search");
    private static final By CREATE_BUTTON = By.cssSelector("a[href='/employee/employee-view-new/']");
    private static final By RESULT_ROWS = By.cssSelector("#view-container tr.cursor-pointer");
    private static final By NO_RESULTS_TEXT =
            By.xpath("//p[contains(normalize-space(),'No filtered records found at the moment')]");
    // Suggestion dropdown ("Search Badge ID for: ...") that opens while typing in the search box.
    // Class name taken from the page's own script, which hides it when the box loses focus.
    private static final By SEARCH_SUGGESTIONS = By.cssSelector("#filterForm .search-field-dropdown");
    // Used when "not found" is an acceptable answer, so the check returns false instead of throwing.
    private static final Duration RESULT_WAIT = Duration.ofSeconds(10);

    /** Opens the employee list and waits for the search box and the first rows. */
    public void open() {
        driver.get(ConfigReader.getBaseUrl() + LIST_PATH);
        waits.waitForVisible(SEARCH_BOX);
        waits.waitForVisible(RESULT_ROWS);
    }

    /** Clicks the Create button that opens the Add New Employee form. */
    public void clickCreate() {
        click(CREATE_BUTTON);
    }

    /**
     * Types into the search box and waits until the list has been redrawn with the results.
     * Tab moves focus out of the box, which closes the "Search ... for:" suggestion dropdown
     * so it cannot cover the result rows.
     */
    public void searchFor(String text) {
        WebElement firstOldRow = waits.waitForVisible(RESULT_ROWS);
        type(SEARCH_BOX, text);
        waits.waitForVisible(SEARCH_BOX).sendKeys(Keys.TAB);
        waits.waitForInvisible(SEARCH_SUGGESTIONS);
        waits.waitForStale(firstOldRow);
    }

    /**
     * Returns the text of every result row that contains the given text (call after searchFor).
     * Each row is looked up again through an explicit wait, so a redraw of the list while
     * reading cannot cause a stale-element error.
     */
    public List<String> getRowsContaining(String text) {
        int rowCount = waits.waitForAllVisible(rowContaining(text)).size();
        List<String> rows = new ArrayList<>();
        for (int position = 1; position <= rowCount; position++) {
            rows.add(getText(rowContaining(text, position)));
        }
        return rows;
    }

    /** True if a result row contains both texts, e.g. a name and an email (call after searchFor). */
    public boolean isRowShownWith(String name, String otherText) {
        if (!waits.isVisible(rowContaining(name), RESULT_WAIT)) {
            return false;
        }
        for (String row : getRowsContaining(name)) {
            if (row.contains(otherText)) {
                return true;
            }
        }
        return false;
    }

    /** True when the list shows "No filtered records found at the moment" (call after searchFor). */
    public boolean isNoResultShown() {
        return waits.isVisible(NO_RESULTS_TEXT, RESULT_WAIT);
    }

    /** Clicks the result row containing the text, which opens the employee's profile. */
    public void openResult(String text) {
        click(rowContaining(text));
    }

    private By rowContaining(String text) {
        return By.xpath("//*[@id='view-container']//tr[contains(@class,'cursor-pointer')][contains(.,'"
                + text + "')]");
    }

    /** The n-th (1-based) result row that contains the text. */
    private By rowContaining(String text, int position) {
        return By.xpath("(//*[@id='view-container']//tr[contains(@class,'cursor-pointer')][contains(.,'"
                + text + "')])[" + position + "]");
    }
}
