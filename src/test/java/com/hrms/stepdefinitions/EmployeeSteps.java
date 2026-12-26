package com.hrms.stepdefinitions;

import com.hrms.framework.config.ConfigReader;
import com.hrms.framework.context.ScenarioContext;
import com.hrms.framework.context.TestContext;
import com.hrms.framework.utils.TestDataUtils;
import com.hrms.pages.AddEmployeePage;
import com.hrms.pages.DashboardPage;
import com.hrms.pages.EmployeeListPage;
import com.hrms.pages.EmployeeProfilePage;
import com.hrms.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.SkipException;

import java.util.List;

/**
 * Steps for employee.feature.
 * Steps call page methods and make assertions. They contain no locators and no Selenium calls.
 * Values later steps need (name, email, phone, id, message) are kept in ScenarioContext.
 */
public class EmployeeSteps {

    // ScenarioContext keys
    private static final String FIRST_NAME = "employeeFirstName";
    private static final String LAST_NAME = "employeeLastName";
    private static final String EMAIL = "employeeEmail";
    private static final String PHONE = "employeePhone";
    private static final String EMPLOYEE_ID = "employeeId";
    private static final String SAVE_MESSAGE = "employeeSaveMessage";

    private final ScenarioContext context;
    private final LoginPage loginPage = new LoginPage();
    private final DashboardPage dashboardPage = new DashboardPage();
    private final EmployeeListPage employeeListPage = new EmployeeListPage();
    private final AddEmployeePage addEmployeePage = new AddEmployeePage();
    private final EmployeeProfilePage employeeProfilePage = new EmployeeProfilePage();

    /** PicoContainer passes in the TestContext shared by all steps of the current scenario. */
    public EmployeeSteps(TestContext testContext) {
        this.context = testContext.getScenarioContext();
    }

    /** First step of every Employee scenario: log in with the configured admin, reach the dashboard. */
    @Given("the admin is logged in")
    public void theAdminIsLoggedIn() {
        Assert.assertTrue(loginPage.isLoaded(), "Login page is not displayed");
        loginPage.login(ConfigReader.getUsername(), ConfigReader.getPassword());
        Assert.assertTrue(dashboardPage.isLoaded(), "Dashboard is not displayed after login");
        dashboardPage.closeRegisterBannerIfShown();
    }

    @Given("the existing employee {string} with email {string} is listed")
    public void theExistingEmployeeIsListed(String name, String email) {
        employeeListPage.open();
        employeeListPage.searchFor(name);
        if (!employeeListPage.isRowShownWith(name, email)) {
            // Skipped, not failed: the demo data changed, the application is not broken.
            throw new SkipException("Employee '" + name + "' with email '" + email
                    + "' is not in the demo data, so the duplicate-email check is skipped.");
        }
    }

    @When("the admin opens the new employee form")
    public void theAdminOpensTheNewEmployeeForm() {
        employeeListPage.open();
        employeeListPage.clickCreate();
        Assert.assertTrue(addEmployeePage.isLoaded(), "Add New Employee form is not displayed");
    }

    @When("the admin enters a unique employee with first name {string}, last name {string} and email domain {string}")
    public void theAdminEntersAUniqueEmployee(String firstName, String lastNameBase, String emailDomain) {
        // Unique values for every run, e.g. Test261226183005 / autoemp.test261226183005@example.com
        String suffix = TestDataUtils.uniqueSuffix();
        String lastName = lastNameBase + suffix;
        String email = (firstName + "." + lastName).toLowerCase() + "@" + emailDomain;
        String phone = "555" + suffix.substring(suffix.length() - 7);

        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterLastName(lastName);
        addEmployeePage.enterEmail(email);
        addEmployeePage.enterPhone(phone);

        context.setValue(FIRST_NAME, firstName);
        context.setValue(LAST_NAME, lastName);
        context.setValue(EMAIL, email);
        context.setValue(PHONE, phone);
    }

    @When("the admin enters first name {string} and email {string}")
    public void theAdminEntersFirstNameAndEmail(String firstNameBase, String email) {
        // An empty first name stays empty, because that is the case being tested.
        String firstName = firstNameBase.isEmpty() ? "" : firstNameBase + TestDataUtils.uniqueSuffix();
        addEmployeePage.enterFirstName(firstName);
        addEmployeePage.enterEmail(email);
        context.setValue(FIRST_NAME, firstName);
    }

    @When("the admin saves the employee")
    public void theAdminSavesTheEmployee() {
        // Read the message now: Horilla's messages fade out before later steps run.
        context.setValue(SAVE_MESSAGE, addEmployeePage.saveAndGetMessage());
    }

    @Then("the employee save message is {string}")
    public void theEmployeeSaveMessageIs(String expectedMessage) {
        Assert.assertEquals(context.getValue(SAVE_MESSAGE), expectedMessage, "Wrong save message");
        // The save worked, so the new employee's id is in the URL. Keep it for the profile check.
        context.setValue(EMPLOYEE_ID, addEmployeePage.getCreatedEmployeeId());
    }

    @Then("the employee form shows the validation message {string}")
    public void theEmployeeFormShowsTheValidationMessage(String expectedMessage) {
        Assert.assertEquals(context.getValue(SAVE_MESSAGE), expectedMessage, "Wrong validation message");
    }

    @Then("the employee is not saved")
    public void theEmployeeIsNotSaved() {
        String firstName = context.getValue(FIRST_NAME);
        if (firstName.isEmpty()) {
            // The browser blocked the submit, so the empty form must still be open.
            Assert.assertTrue(addEmployeePage.isStillOnNewEmployeeForm(), "The form was submitted");
        } else {
            // The unique first name must not be found in the employee list.
            employeeListPage.open();
            employeeListPage.searchFor(firstName);
            Assert.assertTrue(employeeListPage.isNoResultShown(), "Employee was saved: " + firstName);
        }
    }

    @When("the admin searches for the new employee")
    public void theAdminSearchesForTheNewEmployee() {
        employeeListPage.open();
        employeeListPage.searchFor(fullName());
    }

    @Then("exactly one employee is listed with the entered email and phone")
    public void exactlyOneEmployeeIsListed() {
        List<String> rows = employeeListPage.getRowsContaining(fullName());
        Assert.assertEquals(rows.size(), 1, "Expected exactly one matching employee, found: " + rows);
        Assert.assertTrue(rows.get(0).contains(context.getValue(EMAIL)), "Email missing in row: " + rows.get(0));
        Assert.assertTrue(rows.get(0).contains(context.getValue(PHONE)), "Phone missing in row: " + rows.get(0));
    }

    @When("the admin opens the new employee's profile")
    public void theAdminOpensTheNewEmployeesProfile() {
        employeeListPage.openResult(fullName());
        employeeProfilePage.waitUntilOpen(context.getValue(EMPLOYEE_ID));
    }

    @Then("the profile shows the entered name, email and phone")
    public void theProfileShowsTheEnteredDetails() {
        Assert.assertTrue(employeeProfilePage.isTextShown(fullName()), "Name not shown on profile");
        Assert.assertTrue(employeeProfilePage.isTextShown(context.getValue(EMAIL)), "Email not shown on profile");
        Assert.assertTrue(employeeProfilePage.isTextShown(context.getValue(PHONE)), "Phone not shown on profile");
    }

    private String fullName() {
        return context.getValue(FIRST_NAME) + " " + context.getValue(LAST_NAME);
    }
}
