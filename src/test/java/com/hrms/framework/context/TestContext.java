package com.hrms.framework.context;

/**
 * The object that Cucumber's PicoContainer shares between step definition classes.
 *
 * How it works: when a step class has TestContext as a constructor parameter,
 * PicoContainer creates ONE TestContext for the running scenario and gives the same
 * object to every step class (and the Hooks class) that asks for it.
 * The next scenario gets a brand new TestContext.
 *
 * Right now it only holds the ScenarioContext. Anything else that must be shared inside
 * one scenario can be added here later.
 *
 * It does not hold the WebDriver. The driver is kept in DriverManager, one per thread.
 *
 * Page objects are created directly in step classes with "new LoginPage()".
 *
 * PicoContainer needs a public class with a public constructor, so keep it that way.
 */
public class TestContext {

    private final ScenarioContext scenarioContext = new ScenarioContext();

    public ScenarioContext getScenarioContext() {
        return scenarioContext;
    }
}
