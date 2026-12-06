package com.hybrid.automation.stepdefinitions;

import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.pages.CartPage;
import com.hybrid.automation.pages.ProductsPage;
import com.hybrid.automation.utils.ExtentReportManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions for SauceDemo shopping cart operations.
 */
public class CartSteps {

    private final ScenarioContext context;

    public CartSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the user navigates to the Cart page")
    public void theUserNavigatesToTheCartPage() {
        CartPage cartPage = context.getProductsPage().goToCart();
        context.setCartPage(cartPage);
        Assert.assertTrue(cartPage.isLoaded(), "Cart page did not load.");
        ExtentReportManager.logInfo("Navigated to Shopping Cart page.");
    }

    @Then("the Cart page should contain {string}")
    public void theCartPageShouldContain(String productName) {
        Assert.assertTrue(
                context.getCartPage().isProductInCart(productName),
                "Expected product '" + productName + "' to be in the cart."
        );
    }

    @Then("the cart item count should be {int}")
    public void theCartItemCountShouldBe(int expectedCount) {
        Assert.assertEquals(
                context.getCartPage().getCartItemCount(),
                expectedCount,
                "Unexpected item count in shopping cart."
        );
    }

    @When("the user removes {string} from the Cart page")
    public void theUserRemovesFromTheCartPage(String productName) {
        context.getCartPage().removeProduct(productName);
        ExtentReportManager.logInfo("Removed product from cart: " + productName);
    }

    @When("the user clicks Continue Shopping")
    public void theUserClicksContinueShopping() {
        ProductsPage productsPage = context.getCartPage().clickContinueShopping();
        context.setProductsPage(productsPage);
    }
}
