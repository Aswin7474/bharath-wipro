package com.hybrid.automation.stepdefinitions;

import com.hybrid.automation.base.DriverFactory;
import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.pages.LoginPage;
import com.hybrid.automation.pages.ProductsPage;
import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.ExtentReportManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions for SauceDemo login scenarios.
 */
public class LoginSteps {

    private final ScenarioContext context;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        LoginPage loginPage = new LoginPage(DriverFactory.getDriver()).open();
        context.setLoginPage(loginPage);
        Assert.assertTrue(loginPage.isLoginPageLoaded(), "SauceDemo login page did not load.");
        ExtentReportManager.logInfo("Opened SauceDemo login page.");
    }

    @Given("the user is logged into SauceDemo as a standard user")
    public void theUserIsLoggedIntoSauceDemoAsAStandardUser() {
        theUserIsOnTheSauceDemoLoginPage();
        theUserLogsInWithConfiguredStandardCredentials();
        Assert.assertTrue(context.getProductsPage().isLoaded(), "Products page did not load after standard login.");
    }

    @When("the user logs in with configured standard credentials")
    public void theUserLogsInWithConfiguredStandardCredentials() {
        ProductsPage productsPage = context.getLoginPage().login(
                ConfigReader.get("web.standard.username"),
                ConfigReader.get("web.standard.password")
        );
        context.setProductsPage(productsPage);
        ExtentReportManager.logInfo("Submitted standard user login credentials.");
    }

    @When("the user attempts to log in with username {string} and password {string}")
    public void theUserAttemptsToLogInWithUsernameAndPassword(String username, String password) {
        context.getLoginPage().loginExpectingError(username, password);
        ExtentReportManager.logInfo("Attempted login with username: " + username);
    }

    @Then("the user should be navigated to the Products page")
    public void theUserShouldBeNavigatedToTheProductsPage() {
        ProductsPage productsPage = new ProductsPage(DriverFactory.getDriver());
        context.setProductsPage(productsPage);
        Assert.assertTrue(productsPage.isLoaded(), "Expected Products page to be displayed.");
        Assert.assertEquals(productsPage.getPageTitle(), "Products", "Unexpected page title on Products page.");
    }

    @Then("a login error message containing {string} should be displayed")
    public void aLoginErrorMessageContainingShouldBeDisplayed(String expectedError) {
        Assert.assertTrue(context.getLoginPage().isErrorDisplayed(), "Expected login error banner to be visible.");
        String actualError = context.getLoginPage().getErrorMessage();
        Assert.assertTrue(
                actualError.contains(expectedError),
                "Expected error to contain '" + expectedError + "' but was '" + actualError + "'."
        );
    }
}
