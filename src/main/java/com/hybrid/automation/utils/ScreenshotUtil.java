package com.hybrid.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cross-platform screenshot capture utility returning both saved file paths and Base64 strings.
 */
public final class ScreenshotUtil {

    private static final Logger LOGGER = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
        // Utility class
    }

    /**
     * Captures a PNG screenshot, writes it to the configured screenshots directory,
     * and returns the absolute path. Returns null if capture fails.
     */
    public static Path captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            Path screenshotsDir = ConfigReader.getPath("screenshots.dir");
            Files.createDirectories(screenshotsDir);

            String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            if (safeName.length() > 80) {
                safeName = safeName.substring(0, 80);
            }
            String fileName = safeName + "_" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".png";
            Path destination = screenshotsDir.resolve(fileName);

            byte[] pngBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(destination, pngBytes);
            LOGGER.info("Saved failure screenshot: {}", destination);
            return destination;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Failed to capture screenshot for '{}': {}", testName, e.getMessage());
            return null;
        }
    }

    /**
     * Captures a screenshot as raw PNG bytes (used for Cucumber report embedding).
     */
    public static byte[] captureBytes(WebDriver driver) {
        if (driver == null) {
            return new byte[0];
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    /**
     * Captures a screenshot as a Base64 string (used for self-contained Extent HTML reports).
     */
    public static String captureBase64(WebDriver driver) {
        if (driver == null) {
            return null;
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }
}
