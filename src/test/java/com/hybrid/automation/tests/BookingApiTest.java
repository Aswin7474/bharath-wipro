package com.hybrid.automation.tests;

import com.hybrid.automation.api.APIBase;
import com.hybrid.automation.api.BookingApiClient;
import com.hybrid.automation.api.models.AuthResponse;
import com.hybrid.automation.api.models.Booking;
import com.hybrid.automation.api.models.BookingDates;
import com.hybrid.automation.api.models.BookingResponse;
import com.hybrid.automation.hooks.ExtentTestNGListener;
import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.TestDataUtil;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Standalone TestNG RestAssured test suite for Restful-Booker API.
 * Every test manages its own test data and cleanup so tests never depend on execution order.
 */
@Listeners(ExtentTestNGListener.class)
public class BookingApiTest {

    private final BookingApiClient apiClient = new BookingApiClient();

    @Test(groups = {"api", "smoke"}, description = "Generate valid Restful-Booker authentication token")
    public void testGenerateAuthTokenValid() {
        Response response = apiClient.createAuthToken(
                ConfigReader.get("api.auth.username"),
                ConfigReader.get("api.auth.password")
        );
        response.then().spec(APIBase.getJsonOkResponseSpec());

        AuthResponse authResponse = response.as(AuthResponse.class);
        Assert.assertNotNull(authResponse.getToken(), "Token should not be null.");
        Assert.assertFalse(authResponse.getToken().isBlank(), "Token should not be blank.");
    }

    @Test(groups = {"api", "regression"}, description = "Verify invalid credentials return Bad credentials")
    public void testGenerateAuthTokenInvalid() {
        Response response = apiClient.createAuthToken("wrongUser", "wrongPass");
        response.then().spec(APIBase.getJsonOkResponseSpec());

        AuthResponse authResponse = response.as(AuthResponse.class);
        Assert.assertNull(authResponse.getToken(), "Token must be null for invalid credentials.");
        Assert.assertEquals(authResponse.getReason(), "Bad credentials");
    }

    @Test(groups = {"api", "smoke"}, description = "Retrieve all booking IDs")
    public void testGetAllBookings() {
        Response response = apiClient.getAllBookings();
        response.then().spec(APIBase.getJsonOkResponseSpec());

        List<Integer> bookingIds = response.jsonPath().getList("bookingid");
        Assert.assertNotNull(bookingIds, "Booking ID list should not be null.");
        Assert.assertFalse(bookingIds.isEmpty(), "Expected at least one booking ID.");
    }

    @Test(groups = {"api", "smoke"}, description = "Create booking via POST and fetch it via GET by ID")
    public void testCreateAndGetBookingById() {
        Booking payload = BookingApiClient.buildUniqueBooking();
        String token = apiClient.getValidAuthToken();
        int createdId = 0;

        try {
            Response createResponse = apiClient.createBooking(payload);
            createResponse.then().spec(APIBase.getJsonOkResponseSpec());
            BookingResponse created = createResponse.as(BookingResponse.class);
            createdId = created.getBookingid();

            Assert.assertTrue(createdId > 0, "Booking ID must be positive.");
            Assert.assertEquals(created.getBooking().getFirstname(), payload.getFirstname());
            Assert.assertEquals(created.getBooking().getLastname(), payload.getLastname());

            Response getResponse = apiClient.getBookingById(createdId);
            getResponse.then().spec(APIBase.getJsonOkResponseSpec());
            Booking fetched = getResponse.as(Booking.class);
            Assert.assertEquals(fetched.getFirstname(), payload.getFirstname());
            Assert.assertEquals(fetched.getTotalprice(), payload.getTotalprice());
        } finally {
            apiClient.safeDeleteBooking(createdId, token);
        }
    }

    @Test(groups = {"api", "regression"}, description = "Verify GET non-existent booking returns 404")
    public void testGetNonExistentBookingReturns404() {
        Response response = apiClient.getBookingById(999999999);
        response.then().spec(APIBase.getStatusCodeResponseSpec(404));
    }

    @Test(groups = {"api", "regression"}, description = "Update an existing booking completely using PUT")
    public void testPutUpdateBooking() {
        String token = apiClient.getValidAuthToken();
        BookingResponse created = apiClient.createBooking(BookingApiClient.buildUniqueBooking()).as(BookingResponse.class);
        int bookingId = created.getBookingid();

        try {
            Booking updatedPayload = new Booking(
                    "Ananya_" + TestDataUtil.uniqueSuffix(),
                    "Verma",
                    510,
                    false,
                    new BookingDates(TestDataUtil.futureDate(30), TestDataUtil.futureDate(35)),
                    "Dinner Included"
            );

            Response putResponse = apiClient.updateBooking(bookingId, updatedPayload, token);
            putResponse.then().spec(APIBase.getJsonOkResponseSpec());

            Booking updatedActual = putResponse.as(Booking.class);
            Assert.assertEquals(updatedActual.getFirstname(), updatedPayload.getFirstname());
            Assert.assertEquals(updatedActual.getLastname(), updatedPayload.getLastname());
            Assert.assertEquals(updatedActual.getTotalprice(), updatedPayload.getTotalprice());
            Assert.assertFalse(updatedActual.isDepositpaid());
            Assert.assertEquals(updatedActual.getAdditionalneeds(), "Dinner Included");
        } finally {
            apiClient.safeDeleteBooking(bookingId, token);
        }
    }

    @Test(groups = {"api", "regression"}, description = "Partially update an existing booking using PATCH")
    public void testPatchPartialUpdateBooking() {
        String token = apiClient.getValidAuthToken();
        BookingResponse created = apiClient.createBooking(BookingApiClient.buildUniqueBooking()).as(BookingResponse.class);
        int bookingId = created.getBookingid();

        try {
            Map<String, Object> partialUpdate = new HashMap<>();
            partialUpdate.put("firstname", "Karthik");
            partialUpdate.put("additionalneeds", "Early Check-in");

            Response patchResponse = apiClient.partialUpdateBooking(bookingId, partialUpdate, token);
            patchResponse.then().spec(APIBase.getJsonOkResponseSpec());

            Booking patched = patchResponse.as(Booking.class);
            Assert.assertEquals(patched.getFirstname(), "Karthik");
            Assert.assertEquals(patched.getAdditionalneeds(), "Early Check-in");
            Assert.assertEquals(patched.getLastname(), created.getBooking().getLastname());
        } finally {
            apiClient.safeDeleteBooking(bookingId, token);
        }
    }

    @Test(groups = {"api", "regression"}, description = "Delete booking and verify subsequent GET returns 404")
    public void testDeleteBooking() {
        String token = apiClient.getValidAuthToken();
        BookingResponse created = apiClient.createBooking(BookingApiClient.buildUniqueBooking()).as(BookingResponse.class);
        int bookingId = created.getBookingid();

        Response deleteResponse = apiClient.deleteBooking(bookingId, token);
        deleteResponse.then().spec(APIBase.getStatusCodeResponseSpec(201));

        Response getAfterDelete = apiClient.getBookingById(bookingId);
        getAfterDelete.then().spec(APIBase.getStatusCodeResponseSpec(404));
    }

    @Test(groups = {"api", "regression"}, description = "Verify PUT/DELETE without auth token returns 403 Forbidden")
    public void testUnauthorizedUpdateAndDeleteReturn403() {
        String token = apiClient.getValidAuthToken();
        BookingResponse created = apiClient.createBooking(BookingApiClient.buildUniqueBooking()).as(BookingResponse.class);
        int bookingId = created.getBookingid();

        try {
            Response putNoAuth = apiClient.updateBookingWithoutAuth(bookingId, BookingApiClient.buildUniqueBooking());
            putNoAuth.then().spec(APIBase.getStatusCodeResponseSpec(403));

            Response deleteNoAuth = apiClient.deleteBookingWithoutAuth(bookingId);
            deleteNoAuth.then().spec(APIBase.getStatusCodeResponseSpec(403));
        } finally {
            apiClient.safeDeleteBooking(bookingId, token);
        }
    }
}
