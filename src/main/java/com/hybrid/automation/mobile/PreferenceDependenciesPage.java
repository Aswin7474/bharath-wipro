package com.hybrid.automation.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Page Object for ApiDemos -> Preference -> 3. Preference dependencies screen.
 */
public class PreferenceDependenciesPage extends BaseMobilePage {

    private final By wifiCheckbox = By.id("android:id/checkbox");
    private final By wifiSettingsRow = By.xpath("//android.widget.TextView[@text='WiFi settings']");
    private final By wifiInputBox = By.id("android:id/edit");
    private final By okButton = By.id("android:id/button1");

    public PreferenceDependenciesPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(wifiCheckbox);
    }

    public boolean isWifiChecked() {
        WebElement checkbox = waitUtils.waitForVisibility(wifiCheckbox);
        return Boolean.parseBoolean(checkbox.getAttribute("checked"));
    }

    public PreferenceDependenciesPage enableWifiCheckbox() {
        if (!isWifiChecked()) {
            tap(wifiCheckbox);
        }
        return this;
    }

    public PreferenceDependenciesPage setWifiSettingsName(String wifiName) {
        tap(wifiSettingsRow);
        enterText(wifiInputBox, wifiName);
        tap(okButton);
        return this;
    }

    public String getSavedWifiSettingsName() {
        tap(wifiSettingsRow);
        String value = getText(wifiInputBox);
        tap(okButton);
        return value;
    }
}
