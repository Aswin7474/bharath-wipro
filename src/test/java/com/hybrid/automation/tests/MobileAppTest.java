package com.hybrid.automation.tests;

import com.hybrid.automation.hooks.ExtentTestNGListener;
import com.hybrid.automation.mobile.ApiDemosHomePage;
import com.hybrid.automation.mobile.MobileDriverFactory;
import com.hybrid.automation.mobile.PreferenceDependenciesPage;
import io.appium.java_client.android.AndroidDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * Standalone TestNG Appium mobile test for Android ApiDemos application.
 * Requires a running Appium 2 server (UiAutomator2), an Android emulator/device,
 * and the ApiDemos APK configured in config.properties.
 */
@Listeners(ExtentTestNGListener.class)
public class MobileAppTest {

    @BeforeMethod(alwaysRun = true)
    public void setUpMobileDriver() {
        MobileDriverFactory.initDriver();
    }

    @Test(groups = {"mobile", "regression"}, description = "Configure WiFi preferences in Android ApiDemos app")
    public void testConfigureWifiPreferenceInApiDemos() {
        AndroidDriver driver = MobileDriverFactory.getDriver();
        ApiDemosHomePage homePage = new ApiDemosHomePage(driver);
        Assert.assertTrue(homePage.isHomeLoaded(), "ApiDemos home screen did not load.");

        PreferenceDependenciesPage prefPage = homePage
                .openPreferenceMenu()
                .openPreferenceDependencies();
        Assert.assertTrue(prefPage.isLoaded(), "Preference Dependencies screen did not load.");

        prefPage.enableWifiCheckbox().setWifiSettingsName("HybridQA_WiFi");

        Assert.assertTrue(prefPage.isWifiChecked(), "WiFi checkbox should remain checked.");
        Assert.assertEquals(prefPage.getSavedWifiSettingsName(), "HybridQA_WiFi");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownMobileDriver() {
        MobileDriverFactory.quitDriver();
    }
}
