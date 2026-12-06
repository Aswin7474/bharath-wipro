package com.hybrid.automation.mobile;

import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.WaitUtils;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

/**
 * Base class for Android Mobile Page Objects using explicit waits.
 */
public abstract class BaseMobilePage {

    protected final AndroidDriver driver;
    protected final WaitUtils waitUtils;

    protected BaseMobilePage(AndroidDriver driver) {
        this.driver = driver;
        int waitSeconds = ConfigReader.getInt("mobile.explicit.wait.seconds");
        this.waitUtils = new WaitUtils(driver, waitSeconds);
    }

    protected void tap(By locator) {
        waitUtils.waitForClickable(locator).click();
    }

    protected void enterText(By locator, String text) {
        WebElement element = waitUtils.waitForVisibility(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitUtils.waitForVisibility(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitUtils.waitForVisibility(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }
}
