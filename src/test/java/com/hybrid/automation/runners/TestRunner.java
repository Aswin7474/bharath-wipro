package com.hybrid.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Primary Cucumber-TestNG runner.
 * Supports tag filtering via Maven: -Dcucumber.filter.tags="@ui" / "@api" / "@mobile" / "@smoke".
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {
                "com.hybrid.automation.hooks",
                "com.hybrid.automation.stepdefinitions"
        },
        plugin = {
                "pretty",
                "html:reports/cucumber-reports/cucumber.html",
                "json:reports/cucumber-reports/cucumber.json",
                "com.hybrid.automation.hooks.CucumberErrorListener"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
