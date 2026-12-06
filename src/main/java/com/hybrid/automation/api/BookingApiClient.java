package com.hybrid.automation.api;

import com.hybrid.automation.api.models.AuthRequest;
import com.hybrid.automation.api.models.AuthResponse;
import com.hybrid.automation.api.models.Booking;
import com.hybrid.automation.api.models.BookingDates;
import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.TestDataUtil;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Service client encapsulating Restful-Booker API endpoints (/auth, /booking).
 */
public class BookingApiClient {

    private static final Logger LOGGER = LogManager.getLogger(BookingApiClient.class);

    public Response createAuthToken(String username, String password) {
        AuthRequest payload = new AuthRequest(username, password);
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .body(payload)
                .when()
                .post("/auth")
                .then()
                .extract()
                .response();
    }

    public String getValidAuthToken() {
        Response response = createAuthToken(
                ConfigReader.get("api.auth.username"),
                ConfigReader.get("api.auth.password"));
        AuthResponse auth = response.as(AuthResponse.class);
        if (auth.getToken() == null || auth.getToken().isBlank()) {
            throw new IllegalStateException("Failed to obtain Restful-Booker auth token: " + response.asString());
        }
        return auth.getToken();
    }

    public Response getAllBookings() {
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .when()
                .get("/booking")
                .then()
                .extract()
                .response();
    }

    public Response getBookingById(int bookingId) {
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .get("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    public Response createBooking(Booking booking) {
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .extract()
                .response();
    }

    public Response updateBooking(int bookingId, Booking updatedBooking, String token) {
        return given()
                .spec(APIBase.getAuthenticatedJsonRequestSpec(token))
                .pathParam("id", bookingId)
                .body(updatedBooking)
                .when()
                .put("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    public Response updateBookingWithoutAuth(int bookingId, Booking updatedBooking) {
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .pathParam("id", bookingId)
                .body(updatedBooking)
                .when()
                .put("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    public Response partialUpdateBooking(int bookingId, Map<String, Object> partialFields, String token) {
        return given()
                .spec(APIBase.getAuthenticatedJsonRequestSpec(token))
                .pathParam("id", bookingId)
                .body(partialFields)
                .when()
                .patch("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(APIBase.getAuthenticatedJsonRequestSpec(token))
                .pathParam("id", bookingId)
                .when()
                .delete("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    public Response deleteBookingWithoutAuth(int bookingId) {
        return given()
                .spec(APIBase.getJsonRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .delete("/booking/{id}")
                .then()
                .extract()
                .response();
    }

    /**
     * Best-effort cleanup helper for independent test isolation.
     */
    public void safeDeleteBooking(int bookingId, String token) {
        try {
            if (bookingId > 0 && token != null) {
                Response res = deleteBooking(bookingId, token);
                LOGGER.debug("Cleanup DELETE /booking/{} -> HTTP {}", bookingId, res.statusCode());
            }
        } catch (Exception e) {
            LOGGER.warn("Cleanup delete failed for bookingId={}: {}", bookingId, e.getMessage());
        }
    }

    public static Booking buildUniqueBooking() {
        String suffix = TestDataUtil.uniqueSuffix();
        BookingDates dates = new BookingDates(
                TestDataUtil.futureDate(10),
                TestDataUtil.futureDate(15)
        );
        return new Booking("Aarav_" + suffix, "Sharma", 250, true, dates, "Breakfast");
    }
}
