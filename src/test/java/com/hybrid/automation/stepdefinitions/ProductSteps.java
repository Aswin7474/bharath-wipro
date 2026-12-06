package com.hybrid.automation.stepdefinitions;

import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.utils.ExtentReportManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Step definitions for SauceDemo product catalog interactions and verifications.
 */
public class ProductSteps {

    private final ScenarioContext context;

    public ProductSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the Products page should display {int} products")
    public void theProductsPageShouldDisplayProducts(int expectedCount) {
        int actualCount = context.getProductsPage().getProductCount();
        Assert.assertEquals(actualCount, expectedCount, "Unexpected number of products displayed.");
    }

    @Then("every product name should be non-empty")
    public void everyProductNameShouldBeNonEmpty() {
        List<String> productNames = context.getProductsPage().getAllProductNames();
        Assert.assertFalse(productNames.isEmpty(), "Product name list should not be empty.");
        for (String name : productNames) {
            Assert.assertFalse(name.isBlank(), "Found a blank product name in catalog.");
        }
    }

    @When("the user sorts products by {string}")
    public void theUserSortsProductsBy(String sortOption) {
        context.getProductsPage().sortByVisibleText(sortOption);
        ExtentReportManager.logInfo("Sorted products by: " + sortOption);
    }

    @Then("the product prices should be ordered ascending")
    public void theProductPricesShouldBeOrderedAscending() {
        List<Double> actualPrices = context.getProductsPage().getAllProductPrices();
        List<Double> sortedPrices = new ArrayList<>(actualPrices);
        Collections.sort(sortedPrices);
        Assert.assertEquals(actualPrices, sortedPrices, "Product prices are not sorted in ascending order.");
    }

    @When("the user adds {string} to the cart from the Products page")
    public void theUserAddsToTheCartFromTheProductsPage(String productName) {
        context.getProductsPage().addProductToCart(productName);
        ExtentReportManager.logInfo("Added product to cart: " + productName);
    }

    @When("the user removes {string} from the Products page")
    public void theUserRemovesFromTheProductsPage(String productName) {
        context.getProductsPage().removeProductFromCart(productName);
        ExtentReportManager.logInfo("Removed product from Products page: " + productName);
    }

    @Then("the cart badge count should be {int}")
    public void theCartBadgeCountShouldBe(int expectedCount) {
        Assert.assertEquals(
                context.getProductsPage().getCartBadgeCount(),
                expectedCount,
                "Unexpected shopping cart badge count."
        );
    }
}
