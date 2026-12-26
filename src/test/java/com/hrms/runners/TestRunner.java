package com.hrms.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Starting point of the test run. TestNG runs this class (see testng.xml), and the
 * parent class AbstractTestNGCucumberTests turns every Cucumber scenario into a TestNG test.
 *
 * features : folder with the .feature files
 * glue     : packages where Cucumber looks for step definitions and hooks
 * plugin   : "pretty" prints steps to the console; "html" writes a basic Cucumber report;
 *            ExtentCucumberAdapter writes the Extent report (settings in extent.properties)
 *
 * To run only some scenarios, pass a tag:  mvn test -Dcucumber.filter.tags="@login"
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.hrms.stepdefinitions", "com.hrms.hooks"},
        plugin = {"pretty",
                "html:target/cucumber-report.html",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"}
)
public class TestRunner extends AbstractTestNGCucumberTests {
}
