package com.hybrid.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Utility for loading structured JSON test data from classpath and generating
 * isolated dynamic payloads so tests remain independent of execution order.
 */
public final class TestDataUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private TestDataUtil() {
        // Utility class
    }

    /**
     * Reads a JSON file from classpath (e.g., "testdata/booking-data.json") into a JsonNode tree.
     */
    public static JsonNode readJsonNode(String classpathResource) {
        try (InputStream is = TestDataUtil.class.getClassLoader().getResourceAsStream(classpathResource)) {
            if (is == null) {
                throw new IllegalArgumentException("Test data file not found on classpath: " + classpathResource);
            }
            return OBJECT_MAPPER.readTree(is);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to parse JSON test data: " + classpathResource, e);
        }
    }

    /**
     * Deserializes a JSON file from classpath into the requested POJO type.
     */
    public static <T> T readJsonAs(String classpathResource, Class<T> targetType) {
        try (InputStream is = TestDataUtil.class.getClassLoader().getResourceAsStream(classpathResource)) {
            if (is == null) {
                throw new IllegalArgumentException("Test data file not found on classpath: " + classpathResource);
            }
            return OBJECT_MAPPER.readValue(is, targetType);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to deserialize JSON test data: " + classpathResource, e);
        }
    }

    public static String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 6);
    }

    public static String futureDate(int daysFromToday) {
        return LocalDate.now().plusDays(daysFromToday).toString();
    }

    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }
}
