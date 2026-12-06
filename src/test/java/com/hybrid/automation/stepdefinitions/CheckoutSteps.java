package com.hybrid.automation.stepdefinitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.pages.CartPage;
import com.hybrid.automation.pages.CheckoutPage;
import com.hybrid.automation.utils.ExtentReportManager;
import com.hybrid.automation.utils.TestDataUtil;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions for SauceDemo checkout workflow and validation scenarios.
 */
public class CheckoutSteps {

    private final ScenarioContext context;

    public CheckoutSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the user has added {string} to the cart and opened the Cart page")
    public void theUserHasAddedToTheCartAndOpenedTheCartPage(String productName) {
        context.getProductsPage().addProductToCart(productName);
        CartPage cartPage = context.getProductsPage().goToCart();
        context.setCartPage(cartPage);
        Assert.assertTrue(cartPage.isLoaded(), "Cart page did not load.");
        Assert.assertTrue(cartPage.isProductInCart(productName), "Expected product missing from cart: " + productName);
    }

    @When("the user proceeds to checkout")
    public void theUserProceedsToCheckout() {
        CheckoutPage checkoutPage = context.getCartPage().proceedToCheckout();
        context.setCheckoutPage(checkoutPage);
        Assert.assertTrue(checkoutPage.isStepOneLoaded(), "Checkout Step One page did not load.");
    }

    @When("the user enters valid checkout information from test data")
    public void theUserEntersValidCheckoutInformationFromTestData() {
        JsonNode customer = TestDataUtil.readJsonNode("testdata/checkout-data.json").get("defaultCustomer");
        context.getCheckoutPage()
                .fillCustomerInformation(
                        customer.get("firstName").asText(),
                        customer.get("lastName").asText(),
                        customer.get("postalCode").asText()
                )
                .clickContinue();
        ExtentReportManager.logInfo("Submitted valid checkout customer information.");
    }

    @When("the user submits checkout info with first name {string}, last name {string}, and postal code {string}")
    public void theUserSubmitsCheckoutInfoWithDetails(String firstName, String lastName, String postalCode) {
        context.getCheckoutPage()
                .fillCustomerInformation(firstName, lastName, postalCode)
                .clickContinue();
    }

    @When("the user reviews the checkout overview and finishes the order")
    public void theUserReviewsTheCheckoutOverviewAndFinishesTheOrder() {
        CheckoutPage checkoutPage = context.getCheckoutPage();
        Assert.assertTrue(checkoutPage.isOverviewLoaded(), "Checkout Overview page did not load.");
        Assert.assertFalse(checkoutPage.getOverviewItemNames().isEmpty(), "Checkout overview should list at least one item.");
        Assert.assertTrue(checkoutPage.getTotalText().contains("Total:"), "Checkout overview total label missing.");
        checkoutPage.clickFinish();
        ExtentReportManager.logInfo("Completed checkout order submission.");
    }

    @Then("the order confirmation header {string} should be displayed")
    public void theOrderConfirmationHeaderShouldBeDisplayed(String expectedHeader) {
        CheckoutPage checkoutPage = context.getCheckoutPage();
        Assert.assertTrue(checkoutPage.isOrderComplete(), "Order confirmation screen was not displayed.");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(), expectedHeader, "Unexpected order confirmation header.");
    }

    @Then("a checkout error message containing {string} should be displayed")
    public void aCheckoutErrorMessageContainingShouldBeDisplayed(String expectedError) {
        CheckoutPage checkoutPage = context.getCheckoutPage();
        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Expected checkout validation error message.");
        String actualError = checkoutPage.getErrorMessage();
        Assert.assertTrue(
                actualError.contains(expectedError),
                "Expected error to contain '" + expectedError + "' but found '" + actualError + "'."
        );
    }
}
