package com.hrms.pages;

import com.hrms.framework.pages.BasePage;
import org.openqa.selenium.By;

/**
 * Horilla HR dashboard (https://hr.demo.horilla.com/dashboard/) and the parts of the
 * page header and sidebar that appear on it: user menu, logout link and main menu.
 *
 * All locators were taken from the live page during inspection.
 */
public class DashboardPage extends BasePage {

    private static final String DASHBOARD_URL_PART = "/dashboard/";
    private static final By PAGE_HEADING = By.tagName("h1");
    // The logout link sits inside the user menu; the button just before that menu opens it.
    private static final By USER_MENU_BUTTON = By.xpath(
            "//a[@href='/logout/']/ancestor::div[contains(@class,'dropdown-content')]/preceding-sibling::button");
    private static final By LOGOUT_LINK = By.cssSelector("a[href='/logout/']");
    // "Register this installation" banner at the bottom of every page. It can cover buttons.
    private static final By REGISTER_BANNER_CLOSE = By.id("rg-remind-close");

    /** True when the dashboard URL is open and the heading says "Dashboard". */
    public boolean isLoaded() {
        waits.waitForUrlContains(DASHBOARD_URL_PART);
        return getText(PAGE_HEADING).equals("Dashboard");
    }

    /** Closes the registration banner if it is shown. It stays closed for the rest of the session. */
    public void closeRegisterBannerIfShown() {
        if (isDisplayed(REGISTER_BANNER_CLOSE)) {
            click(REGISTER_BANNER_CLOSE);
        }
    }

    /** True if the sidebar has a main menu item with this exact text, e.g. "Employee". */
    public boolean isMenuItemDisplayed(String menuName) {
        By menuItem = By.xpath("//button[contains(@class,'sideboxmain')][normalize-space()='" + menuName + "']");
        return isDisplayed(menuItem);
    }

    /** True if the header shows this user name, e.g. "Adam Admin". */
    public boolean isUserNameDisplayed(String userName) {
        By userNameText = By.xpath("//button//h5[normalize-space()='" + userName + "']");
        return isDisplayed(userNameText);
    }

    /** Opens the user menu in the header and clicks Logout. */
    public void logout() {
        click(USER_MENU_BUTTON);
        click(LOGOUT_LINK);
    }

    /** Opens the dashboard URL directly, e.g. to check that it is protected after logout. */
    public void openDirectly(String baseUrl) {
        driver.get(baseUrl + "dashboard/");
    }
}
