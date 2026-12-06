package com.hybrid.automation.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

/**
 * Page Object for ApiDemos Android application main navigation and Preference menu.
 */
public class ApiDemosHomePage extends BaseMobilePage {

    private final By preferenceMenu = AppiumBy.accessibilityId("Preference");
    private final By preferenceDependenciesOption = AppiumBy.accessibilityId("3. Preference dependencies");

    public ApiDemosHomePage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isHomeLoaded() {
        return isDisplayed(preferenceMenu);
    }

    public ApiDemosHomePage openPreferenceMenu() {
        tap(preferenceMenu);
        return this;
    }

    public PreferenceDependenciesPage openPreferenceDependencies() {
        tap(preferenceDependenciesOption);
        return new PreferenceDependenciesPage(driver);
    }
}
