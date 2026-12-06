package com.hybrid.automation.pages;

import com.hybrid.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/**
 * Page Object covering SauceDemo Checkout Steps (Your Information, Overview, and Order Complete).
 */
public class CheckoutPage extends BasePage {

    private final By pageTitle = By.cssSelector("span.title");

    // Step One: Your Information
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By errorBanner = By.cssSelector("h3[data-test='error']");

    // Step Two: Overview
    private final By overviewItemNames = By.cssSelector("div.cart_item div.inventory_item_name");
    private final By subtotalLabel = By.cssSelector("div.summary_subtotal_label");
    private final By taxLabel = By.cssSelector("div.summary_tax_label");
    private final By totalLabel = By.cssSelector("div.summary_total_label");
    private final By finishButton = By.id("finish");

    // Step Three: Complete
    private final By completeHeader = By.cssSelector("h2.complete-header");
    private final By completeText = By.cssSelector("div.complete-text");
    private final By backHomeButton = By.id("back-to-products");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public boolean isStepOneLoaded() {
        return isDisplayed(firstNameInput) && "Checkout: Your Information".equalsIgnoreCase(getText(pageTitle));
    }

    public CheckoutPage fillCustomerInformation(String firstName, String lastName, String postalCode) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(postalCodeInput, postalCode);
        return this;
    }

    public CheckoutPage clickContinue() {
        click(continueButton);
        return this;
    }

    public CartPage clickCancel() {
        click(cancelButton);
        return new CartPage(driver);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorBanner);
    }

    public String getErrorMessage() {
        return getText(errorBanner);
    }

    public boolean isOverviewLoaded() {
        return isDisplayed(finishButton) && "Checkout: Overview".equalsIgnoreCase(getText(pageTitle));
    }

    public List<String> getOverviewItemNames() {
        waitUtils.waitForAllVisible(overviewItemNames);
        return findAll(overviewItemNames).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public String getSubtotalText() {
        return getText(subtotalLabel);
    }

    public String getTaxText() {
        return getText(taxLabel);
    }

    public String getTotalText() {
        return getText(totalLabel);
    }

    public CheckoutPage clickFinish() {
        click(finishButton);
        return this;
    }

    public boolean isOrderComplete() {
        return isDisplayed(completeHeader);
    }

    public String getConfirmationHeader() {
        return getText(completeHeader);
    }

    public String getConfirmationText() {
        return getText(completeText);
    }

    public ProductsPage clickBackHome() {
        click(backHomeButton);
        return new ProductsPage(driver);
    }
}
