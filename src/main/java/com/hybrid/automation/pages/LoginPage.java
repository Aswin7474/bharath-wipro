package com.hybrid.automation.pages;

import com.hybrid.automation.base.BasePage;
import com.hybrid.automation.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for SauceDemo Login page.
 */
public class LoginPage extends BasePage {

    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorBanner = By.cssSelector("h3[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("web.base.url"));
        waitUtils.waitForVisibility(loginButton);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
    }

    public ProductsPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new ProductsPage(driver);
    }

    public LoginPage loginExpectingError(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        waitUtils.waitForVisibility(errorBanner);
        return this;
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorBanner);
    }

    public String getErrorMessage() {
        return getText(errorBanner);
    }

    public boolean isLoginPageLoaded() {
        return isDisplayed(loginButton);
    }
}
