package com.hrms.stepdefinitions;

import com.hrms.framework.config.ConfigReader;
import com.hrms.framework.context.TestContext;
import com.hrms.pages.DashboardPage;
import com.hrms.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Steps for login.feature.
 * Steps call page methods and make assertions. They contain no locators and no Selenium calls.
 */
public class LoginSteps {

    // Value used in the feature file to mean "the real username from secrets.properties".
    private static final String CONFIGURED_USERNAME = "configured";
    // ScenarioContext key for the error message captured right after a login attempt.
    private static final String LOGIN_ERROR_MESSAGE = "loginErrorMessage";

    private final TestContext testContext;
    private final LoginPage loginPage = new LoginPage();
    private final DashboardPage dashboardPage = new DashboardPage();

    /** PicoContainer passes in the TestContext shared by all steps of the current scenario. */
    public LoginSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        Assert.assertTrue(loginPage.isLoaded(), "Login page is not displayed");
    }

    @When("the user logs in with valid credentials")
    public void theUserLogsInWithValidCredentials() {
        loginPage.login(ConfigReader.getUsername(), ConfigReader.getPassword());
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWith(String username, String password) {
        if (username.equals(CONFIGURED_USERNAME)) {
            username = ConfigReader.getUsername();
        }
        loginPage.login(username, password);
        // Read the message now: the alert fades out before later steps run.
        testContext.getScenarioContext().setValue(LOGIN_ERROR_MESSAGE, loginPage.getErrorMessageIfShown());
    }

    @Then("the dashboard is displayed")
    public void theDashboardIsDisplayed() {
        Assert.assertTrue(dashboardPage.isLoaded(), "Dashboard is not displayed after login");
        dashboardPage.closeRegisterBannerIfShown();
    }

    @Then("the main menu shows {string} and {string}")
    public void theMainMenuShows(String firstMenu, String secondMenu) {
        Assert.assertTrue(dashboardPage.isMenuItemDisplayed(firstMenu), "Menu item missing: " + firstMenu);
        Assert.assertTrue(dashboardPage.isMenuItemDisplayed(secondMenu), "Menu item missing: " + secondMenu);
    }

    @Then("the header shows the user name {string}")
    public void theHeaderShowsTheUserName(String userName) {
        Assert.assertTrue(dashboardPage.isUserNameDisplayed(userName), "User name not shown in header: " + userName);
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        dashboardPage.logout();
    }

    @When("the user opens the dashboard URL directly")
    public void theUserOpensTheDashboardUrlDirectly() {
        dashboardPage.openDirectly(ConfigReader.getBaseUrl());
    }

    @Then("the login page is displayed")
    public void theLoginPageIsDisplayed() {
        Assert.assertTrue(loginPage.isLoaded(), "Login page is not displayed");
    }

    @Then("the login error message is {string}")
    public void theLoginErrorMessageIs(String expectedMessage) {
        // "" is expected when Horilla shows no message (empty username and password).
        String actualMessage = testContext.getScenarioContext().getValue(LOGIN_ERROR_MESSAGE);
        Assert.assertEquals(actualMessage, expectedMessage, "Wrong login error message");
    }
}
