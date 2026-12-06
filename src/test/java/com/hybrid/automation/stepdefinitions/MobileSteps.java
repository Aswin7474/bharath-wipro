package com.hybrid.automation.stepdefinitions;

import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.mobile.ApiDemosHomePage;
import com.hybrid.automation.mobile.MobileDriverFactory;
import com.hybrid.automation.mobile.PreferenceDependenciesPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions for Android Appium mobile automation scenarios.
 */
public class MobileSteps {

    private final ScenarioContext context;

    public MobileSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the ApiDemos Android application is launched")
    public void theApiDemosAndroidApplicationIsLaunched() {
        ApiDemosHomePage homePage = new ApiDemosHomePage(MobileDriverFactory.getDriver());
        context.setApiDemosHomePage(homePage);
        Assert.assertTrue(homePage.isHomeLoaded(), "ApiDemos home screen did not load.");
    }

    @When("the user navigates to Preference Dependencies")
    public void theUserNavigatesToPreferenceDependencies() {
        PreferenceDependenciesPage prefPage = context.getApiDemosHomePage()
                .openPreferenceMenu()
                .openPreferenceDependencies();
        context.setPreferenceDependenciesPage(prefPage);
        Assert.assertTrue(prefPage.isLoaded(), "Preference Dependencies screen did not load.");
    }

    @When("the user enables the WiFi checkbox and sets WiFi name to {string}")
    public void theUserEnablesTheWifiCheckboxAndSetsWifiNameTo(String wifiName) {
        context.getPreferenceDependenciesPage()
                .enableWifiCheckbox()
                .setWifiSettingsName(wifiName);
    }

    @Then("the WiFi checkbox should remain enabled")
    public void theWifiCheckboxShouldRemainEnabled() {
        Assert.assertTrue(
                context.getPreferenceDependenciesPage().isWifiChecked(),
                "Expected WiFi checkbox to remain checked."
        );
    }

    @Then("the saved WiFi settings name should be {string}")
    public void theSavedWifiSettingsNameShouldBe(String expectedWifiName) {
        Assert.assertEquals(
                context.getPreferenceDependenciesPage().getSavedWifiSettingsName(),
                expectedWifiName,
                "Saved WiFi settings name did not match."
        );
    }
}
