package com.hybrid.automation.pages;

import com.hybrid.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * Page Object for SauceDemo Products (Inventory) page.
 */
public class ProductsPage extends BasePage {

    private final By pageTitle = By.cssSelector("span.title");
    private final By inventoryItems = By.cssSelector("div.inventory_item");
    private final By inventoryItemName = By.cssSelector("div.inventory_item_name");
    private final By inventoryItemPrice = By.cssSelector("div.inventory_item_price");
    private final By sortDropdown = By.cssSelector("select.product_sort_container");
    private final By cartBadge = By.cssSelector("span.shopping_cart_badge");
    private final By cartLink = By.cssSelector("a.shopping_cart_link");
    private final By burgerMenuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle) && "Products".equalsIgnoreCase(getPageTitle());
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        waitUtils.waitForAllVisible(inventoryItems);
        return findAll(inventoryItems).size();
    }

    public List<String> getAllProductNames() {
        waitUtils.waitForAllVisible(inventoryItemName);
        return findAll(inventoryItemName).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public List<Double> getAllProductPrices() {
        waitUtils.waitForAllVisible(inventoryItemPrice);
        return findAll(inventoryItemPrice).stream()
                .map(el -> el.getText().replace("$", "").trim())
                .map(Double::parseDouble)
                .toList();
    }

    public ProductsPage addProductToCart(String productName) {
        clickProductButton(productName, "Add to cart");
        return this;
    }

    public ProductsPage removeProductFromCart(String productName) {
        clickProductButton(productName, "Remove");
        return this;
    }

    private void clickProductButton(String productName, String expectedButtonText) {
        waitUtils.waitForAllVisible(inventoryItems);
        for (WebElement item : findAll(inventoryItems)) {
            String name = item.findElement(inventoryItemName).getText().trim();
            if (name.equalsIgnoreCase(productName.trim())) {
                WebElement button = item.findElement(By.tagName("button"));
                if (!button.getText().trim().equalsIgnoreCase(expectedButtonText)) {
                    throw new IllegalStateException(
                            "Expected button '" + expectedButtonText + "' for product '" + productName
                                    + "', but found '" + button.getText().trim() + "'.");
                }
                waitUtils.waitForClickable(button).click();
                return;
            }
        }
        throw new NoSuchElementException("Product not found in inventory: " + productName);
    }

    public int getCartBadgeCount() {
        List<WebElement> badges = findAll(cartBadge);
        if (badges.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }

    public ProductsPage sortByVisibleText(String visibleText) {
        WebElement dropdown = waitUtils.waitForClickable(sortDropdown);
        new Select(dropdown).selectByVisibleText(visibleText);
        return this;
    }

    public CartPage goToCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(burgerMenuButton);
        click(logoutLink);
        return new LoginPage(driver);
    }
}
