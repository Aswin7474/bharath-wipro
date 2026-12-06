package com.hybrid.automation.hooks;

import com.hybrid.automation.api.BookingApiClient;
import com.hybrid.automation.api.models.Booking;
import com.hybrid.automation.mobile.ApiDemosHomePage;
import com.hybrid.automation.mobile.PreferenceDependenciesPage;
import com.hybrid.automation.pages.CartPage;
import com.hybrid.automation.pages.CheckoutPage;
import com.hybrid.automation.pages.LoginPage;
import com.hybrid.automation.pages.ProductsPage;
import io.restassured.response.Response;

/**
 * Per-scenario dependency-injected context managed by Cucumber PicoContainer.
 * Keeps state isolated across scenarios and safe for parallel execution.
 */
public class ScenarioContext {

    // UI Page Objects
    private LoginPage loginPage;
    private ProductsPage productsPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    // API State
    private final BookingApiClient bookingApiClient = new BookingApiClient();
    private Response lastApiResponse;
    private Booking submittedBooking;
    private Booking updatedBooking;
    private int createdBookingId;
    private String authToken;
    private boolean bookingDeleted;

    // Mobile Page Objects
    private ApiDemosHomePage apiDemosHomePage;
    private PreferenceDependenciesPage preferenceDependenciesPage;

    public LoginPage getLoginPage() {
        return loginPage;
    }

    public void setLoginPage(LoginPage loginPage) {
        this.loginPage = loginPage;
    }

    public ProductsPage getProductsPage() {
        return productsPage;
    }

    public void setProductsPage(ProductsPage productsPage) {
        this.productsPage = productsPage;
    }

    public CartPage getCartPage() {
        return cartPage;
    }

    public void setCartPage(CartPage cartPage) {
        this.cartPage = cartPage;
    }

    public CheckoutPage getCheckoutPage() {
        return checkoutPage;
    }

    public void setCheckoutPage(CheckoutPage checkoutPage) {
        this.checkoutPage = checkoutPage;
    }

    public BookingApiClient getBookingApiClient() {
        return bookingApiClient;
    }

    public Response getLastApiResponse() {
        return lastApiResponse;
    }

    public void setLastApiResponse(Response lastApiResponse) {
        this.lastApiResponse = lastApiResponse;
    }

    public Booking getSubmittedBooking() {
        return submittedBooking;
    }

    public void setSubmittedBooking(Booking submittedBooking) {
        this.submittedBooking = submittedBooking;
    }

    public Booking getUpdatedBooking() {
        return updatedBooking;
    }

    public void setUpdatedBooking(Booking updatedBooking) {
        this.updatedBooking = updatedBooking;
    }

    public int getCreatedBookingId() {
        return createdBookingId;
    }

    public void setCreatedBookingId(int createdBookingId) {
        this.createdBookingId = createdBookingId;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public boolean isBookingDeleted() {
        return bookingDeleted;
    }

    public void setBookingDeleted(boolean bookingDeleted) {
        this.bookingDeleted = bookingDeleted;
    }

    public ApiDemosHomePage getApiDemosHomePage() {
        return apiDemosHomePage;
    }

    public void setApiDemosHomePage(ApiDemosHomePage apiDemosHomePage) {
        this.apiDemosHomePage = apiDemosHomePage;
    }

    public PreferenceDependenciesPage getPreferenceDependenciesPage() {
        return preferenceDependenciesPage;
    }

    public void setPreferenceDependenciesPage(PreferenceDependenciesPage preferenceDependenciesPage) {
        this.preferenceDependenciesPage = preferenceDependenciesPage;
    }
}
