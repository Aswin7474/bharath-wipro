package com.hybrid.automation.pages;

import com.hybrid.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for SauceDemo Shopping Cart page.
 */
public class CartPage extends BasePage {

    private final By pageTitle = By.cssSelector("span.title");
    private final By cartItems = By.cssSelector("div.cart_item");
    private final By cartItemName = By.cssSelector("div.inventory_item_name");
    private final By removeButton = By.cssSelector("button.cart_button");
    private final By continueShoppingButton = By.id("continue-shopping");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle) && "Your Cart".equalsIgnoreCase(getPageTitle());
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getCartItemCount() {
        return findAll(cartItems).size();
    }

    public List<String> getCartItemNames() {
        return findAll(cartItems).stream()
                .map(item -> item.findElement(cartItemName).getText().trim())
                .toList();
    }

    public boolean isProductInCart(String productName) {
        return getCartItemNames().stream()
                .anyMatch(name -> name.equalsIgnoreCase(productName.trim()));
    }

    public CartPage removeProduct(String productName) {
        for (WebElement item : findAll(cartItems)) {
            String name = item.findElement(cartItemName).getText().trim();
            if (name.equalsIgnoreCase(productName.trim())) {
                WebElement button = item.findElement(removeButton);
                waitUtils.waitForClickable(button).click();
                return this;
            }
        }
        throw new NoSuchElementException("Product not found in cart: " + productName);
    }

    public ProductsPage clickContinueShopping() {
        click(continueShoppingButton);
        return new ProductsPage(driver);
    }

    public CheckoutPage proceedToCheckout() {
        click(checkoutButton);
        return new CheckoutPage(driver);
    }
}
