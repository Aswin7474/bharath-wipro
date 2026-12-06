package com.hybrid.automation.stepdefinitions;

import com.hybrid.automation.api.APIBase;
import com.hybrid.automation.api.BookingApiClient;
import com.hybrid.automation.api.models.AuthResponse;
import com.hybrid.automation.api.models.Booking;
import com.hybrid.automation.api.models.BookingDates;
import com.hybrid.automation.api.models.BookingResponse;
import com.hybrid.automation.hooks.ScenarioContext;
import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.ExtentReportManager;
import com.hybrid.automation.utils.TestDataUtil;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step definitions for Restful-Booker API BDD scenarios.
 */
public class BookingApiSteps {

    private final ScenarioContext context;

    public BookingApiSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the client requests an auth token with valid configured credentials")
    public void theClientRequestsAnAuthTokenWithValidConfiguredCredentials() {
        Response response = context.getBookingApiClient().createAuthToken(
                ConfigReader.get("api.auth.username"),
                ConfigReader.get("api.auth.password")
        );
        context.setLastApiResponse(response);
        ExtentReportManager.logInfo("Requested auth token -> HTTP " + response.statusCode());
    }

    @When("the client requests an auth token with username {string} and password {string}")
    public void theClientRequestsAnAuthTokenWithUsernameAndPassword(String username, String password) {
        Response response = context.getBookingApiClient().createAuthToken(username, password);
        context.setLastApiResponse(response);
    }

    @Then("the API response status code should be {int}")
    public void theApiResponseStatusCodeShouldBe(int expectedStatusCode) {
        Response response = context.getLastApiResponse();
        response.then().spec(APIBase.getStatusCodeResponseSpec(expectedStatusCode));
        Assert.assertEquals(response.statusCode(), expectedStatusCode, "Unexpected HTTP status code.");
    }

    @Then("the auth response should contain a non-empty token")
    public void theAuthResponseShouldContainANonEmptyToken() {
        AuthResponse auth = context.getLastApiResponse().as(AuthResponse.class);
        Assert.assertNotNull(auth.getToken(), "Auth token should not be null.");
        Assert.assertFalse(auth.getToken().isBlank(), "Auth token should not be blank.");
        context.setAuthToken(auth.getToken());
    }

    @Then("the auth response reason should be {string}")
    public void theAuthResponseReasonShouldBe(String expectedReason) {
        AuthResponse auth = context.getLastApiResponse().as(AuthResponse.class);
        Assert.assertNull(auth.getToken(), "Invalid auth request should not return a token.");
        Assert.assertEquals(auth.getReason(), expectedReason, "Unexpected auth failure reason.");
    }

    @When("the client requests all bookings")
    public void theClientRequestsAllBookings() {
        Response response = context.getBookingApiClient().getAllBookings();
        context.setLastApiResponse(response);
    }

    @Then("the bookings list should not be empty")
    public void theBookingsListShouldNotBeEmpty() {
        context.getLastApiResponse().then().spec(APIBase.getJsonOkResponseSpec());
        List<Integer> bookingIds = context.getLastApiResponse().jsonPath().getList("bookingid");
        Assert.assertNotNull(bookingIds, "Bookings list should not be null.");
        Assert.assertFalse(bookingIds.isEmpty(), "Expected at least one booking ID from GET /booking.");
    }

    @When("the client creates a unique booking via POST")
    public void theClientCreatesAUniqueBookingViaPost() {
        Booking payload = BookingApiClient.buildUniqueBooking();
        context.setSubmittedBooking(payload);

        Response response = context.getBookingApiClient().createBooking(payload);
        context.setLastApiResponse(response);

        if (response.statusCode() == 200) {
            BookingResponse created = response.as(BookingResponse.class);
            context.setCreatedBookingId(created.getBookingid());
            ExtentReportManager.logInfo("Created booking ID: " + created.getBookingid());
        }
    }

    @Given("an existing booking has been created for the test")
    public void anExistingBookingHasBeenCreatedForTheTest() {
        theClientCreatesAUniqueBookingViaPost();
        theApiResponseStatusCodeShouldBe(200);
        Assert.assertTrue(context.getCreatedBookingId() > 0, "Expected positive booking ID.");
    }

    @Then("the created booking response should match the submitted payload")
    public void theCreatedBookingResponseShouldMatchTheSubmittedPayload() {
        context.getLastApiResponse().then().spec(APIBase.getJsonOkResponseSpec());
        BookingResponse created = context.getLastApiResponse().as(BookingResponse.class);
        Assert.assertTrue(created.getBookingid() > 0, "Created bookingid must be positive.");
        assertBookingMatches(created.getBooking(), context.getSubmittedBooking());
    }

    @When("the client retrieves the created booking by ID")
    public void theClientRetrievesTheCreatedBookingById() {
        Response response = context.getBookingApiClient().getBookingById(context.getCreatedBookingId());
        context.setLastApiResponse(response);
    }

    @When("the client requests booking with ID {int}")
    public void theClientRequestsBookingWithId(int bookingId) {
        Response response = context.getBookingApiClient().getBookingById(bookingId);
        context.setLastApiResponse(response);
    }

    @Then("the retrieved booking details should match the created booking")
    public void theRetrievedBookingDetailsShouldMatchTheCreatedBooking() {
        context.getLastApiResponse().then().spec(APIBase.getJsonOkResponseSpec());
        Booking retrieved = context.getLastApiResponse().as(Booking.class);
        assertBookingMatches(retrieved, context.getSubmittedBooking());
    }

    @When("the client updates the booking completely with PUT using a valid auth token")
    public void theClientUpdatesTheBookingCompletelyWithPutUsingAValidAuthToken() {
        String token = context.getBookingApiClient().getValidAuthToken();
        context.setAuthToken(token);

        Booking updated = new Booking(
                "Meera_" + TestDataUtil.uniqueSuffix(),
                "Kapoor",
                420,
                false,
                new BookingDates(TestDataUtil.futureDate(20), TestDataUtil.futureDate(25)),
                "Late Checkout"
        );
        context.setUpdatedBooking(updated);

        Response response = context.getBookingApiClient().updateBooking(context.getCreatedBookingId(), updated, token);
        context.setLastApiResponse(response);
    }

    @Then("the updated booking should reflect the new values")
    public void theUpdatedBookingShouldReflectTheNewValues() {
        context.getLastApiResponse().then().spec(APIBase.getJsonOkResponseSpec());
        Booking actual = context.getLastApiResponse().as(Booking.class);
        assertBookingMatches(actual, context.getUpdatedBooking());
    }

    @When("the client partially updates the booking firstname to {string} and additionalneeds to {string}")
    public void theClientPartiallyUpdatesTheBooking(String firstname, String additionalNeeds) {
        String token = context.getBookingApiClient().getValidAuthToken();
        context.setAuthToken(token);

        Map<String, Object> patchPayload = new HashMap<>();
        patchPayload.put("firstname", firstname);
        patchPayload.put("additionalneeds", additionalNeeds);

        Response response = context.getBookingApiClient().partialUpdateBooking(
                context.getCreatedBookingId(), patchPayload, token);
        context.setLastApiResponse(response);
    }

    @Then("the booking firstname should be {string} and additionalneeds should be {string}")
    public void theBookingFirstnameAndAdditionalNeedsShouldBe(String expectedFirst, String expectedNeeds) {
        context.getLastApiResponse().then().spec(APIBase.getJsonOkResponseSpec());
        Booking actual = context.getLastApiResponse().as(Booking.class);
        Assert.assertEquals(actual.getFirstname(), expectedFirst, "Firstname mismatch after PATCH.");
        Assert.assertEquals(actual.getAdditionalneeds(), expectedNeeds, "Additionalneeds mismatch after PATCH.");
    }

    @When("the client deletes the booking using a valid auth token")
    public void theClientDeletesTheBookingUsingAValidAuthToken() {
        String token = context.getBookingApiClient().getValidAuthToken();
        context.setAuthToken(token);

        Response response = context.getBookingApiClient().deleteBooking(context.getCreatedBookingId(), token);
        context.setLastApiResponse(response);
        if (response.statusCode() == 201) {
            context.setBookingDeleted(true);
        }
    }

    @When("the client attempts to update the booking without an auth token")
    public void theClientAttemptsToUpdateTheBookingWithoutAnAuthToken() {
        Booking updated = BookingApiClient.buildUniqueBooking();
        Response response = context.getBookingApiClient().updateBookingWithoutAuth(context.getCreatedBookingId(), updated);
        context.setLastApiResponse(response);
    }

    @When("the client attempts to delete the booking without an auth token")
    public void theClientAttemptsToDeleteTheBookingWithoutAnAuthToken() {
        Response response = context.getBookingApiClient().deleteBookingWithoutAuth(context.getCreatedBookingId());
        context.setLastApiResponse(response);
    }

    private void assertBookingMatches(Booking actual, Booking expected) {
        Assert.assertEquals(actual.getFirstname(), expected.getFirstname(), "Firstname mismatch.");
        Assert.assertEquals(actual.getLastname(), expected.getLastname(), "Lastname mismatch.");
        Assert.assertEquals(actual.getTotalprice(), expected.getTotalprice(), "Totalprice mismatch.");
        Assert.assertEquals(actual.isDepositpaid(), expected.isDepositpaid(), "Depositpaid mismatch.");
        Assert.assertEquals(actual.getAdditionalneeds(), expected.getAdditionalneeds(), "Additionalneeds mismatch.");
        Assert.assertEquals(actual.getBookingdates().getCheckin(), expected.getBookingdates().getCheckin(), "Checkin date mismatch.");
        Assert.assertEquals(actual.getBookingdates().getCheckout(), expected.getBookingdates().getCheckout(), "Checkout date mismatch.");
    }
}
