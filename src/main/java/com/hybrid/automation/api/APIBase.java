package com.hybrid.automation.api;

import com.hybrid.automation.utils.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Reusable RestAssured base providing RequestSpecification and ResponseSpecification builders.
 */
public final class APIBase {

    private APIBase() {
        // Utility class
    }

    public static RequestSpecification getJsonRequestSpec() {
        int timeoutMs = ConfigReader.getInt("api.timeout.seconds") * 1000;

        RestAssuredConfig config = RestAssuredConfig.config()
                .encoderConfig(EncoderConfig.encoderConfig()
                        .appendDefaultContentCharsetToContentTypeIfUndefined(false))
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));

        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.base.url"))
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .setConfig(config)
                .log(LogDetail.URI)
                .build();
    }

    public static RequestSpecification getAuthenticatedJsonRequestSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(getJsonRequestSpec())
                .addHeader("Cookie", "token=" + token)
                .build();
    }

    public static ResponseSpecification getJsonOkResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .build();
    }

    public static ResponseSpecification getStatusCodeResponseSpec(int expectedStatusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedStatusCode)
                .build();
    }
}
