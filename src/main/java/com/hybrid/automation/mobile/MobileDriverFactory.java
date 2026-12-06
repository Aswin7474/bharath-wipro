package com.hybrid.automation.mobile;

import com.hybrid.automation.utils.ConfigReader;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Thread-safe Appium AndroidDriver factory using UiAutomator2Options.
 * Supports configuring emulator device name, APK path, and Appium server URL via config.properties.
 */
public final class MobileDriverFactory {

    private static final Logger LOGGER = LogManager.getLogger(MobileDriverFactory.class);
    private static final ThreadLocal<AndroidDriver> MOBILE_DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private MobileDriverFactory() {
        // Utility class
    }

    public static AndroidDriver initDriver() {
        String serverUrl = ConfigReader.get("mobile.appium.server.url");
        String platformName = ConfigReader.getOrDefault("mobile.platform.name", "Android");
        String automationName = ConfigReader.getOrDefault("mobile.automation.name", "UiAutomator2");
        String deviceName = ConfigReader.get("mobile.device.name");
        String platformVersion = ConfigReader.getOrDefault("mobile.platform.version", "");
        String appPackage = ConfigReader.getOrDefault("mobile.app.package", "");
        String appActivity = ConfigReader.getOrDefault("mobile.app.activity", "");
        int newCommandTimeout = ConfigReader.getInt("mobile.new.command.timeout.seconds");

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(platformName)
                .setAutomationName(automationName)
                .setDeviceName(deviceName)
                .setNewCommandTimeout(Duration.ofSeconds(newCommandTimeout));

        if (!platformVersion.isBlank()) {
            options.setPlatformVersion(platformVersion);
        }

        String rawAppPath = ConfigReader.getOrDefault("mobile.app.path", "");
        if (!rawAppPath.isBlank()) {
            Path resolvedAppPath = ConfigReader.getPath("mobile.app.path");
            if (!Files.exists(resolvedAppPath)) {
                throw new IllegalStateException(
                        "Configured Android APK not found at: " + resolvedAppPath
                                + ". Place the APK at that path or update mobile.app.path in config.properties.");
            }
            options.setApp(resolvedAppPath.toString());
        }

        if (!appPackage.isBlank()) {
            options.setAppPackage(appPackage);
        }
        if (!appActivity.isBlank()) {
            options.setAppActivity(appActivity);
        }

        LOGGER.info("Initializing Appium AndroidDriver -> server={}, device={}, package={}",
                serverUrl, deviceName, appPackage);

        try {
            AndroidDriver driver = new AndroidDriver(URI.create(serverUrl).toURL(), options);
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            MOBILE_DRIVER_THREAD_LOCAL.set(driver);
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Appium server URL: " + serverUrl, e);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to start Appium AndroidDriver session at " + serverUrl
                            + ". Ensure Appium server and Android emulator (" + deviceName + ") are running.", e);
        }
    }

    public static AndroidDriver getDriver() {
        return MOBILE_DRIVER_THREAD_LOCAL.get();
    }

    public static boolean hasDriver() {
        return MOBILE_DRIVER_THREAD_LOCAL.get() != null;
    }

    public static void terminateConfiguredApp() {
        AndroidDriver driver = MOBILE_DRIVER_THREAD_LOCAL.get();
        String appPackage = ConfigReader.getOrDefault("mobile.app.package", "");
        if (driver != null && !appPackage.isBlank()) {
            try {
                driver.terminateApp(appPackage);
                LOGGER.info("Terminated Android app: {}", appPackage);
            } catch (Exception e) {
                LOGGER.warn("Unable to terminate app '{}': {}", appPackage, e.getMessage());
            }
        }
    }

    public static void quitDriver() {
        AndroidDriver driver = MOBILE_DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                terminateConfiguredApp();
                driver.quit();
                LOGGER.info("Appium AndroidDriver closed cleanly.");
            } catch (Exception e) {
                LOGGER.warn("Error closing Appium AndroidDriver: {}", e.getMessage());
            } finally {
                MOBILE_DRIVER_THREAD_LOCAL.remove();
            }
        }
    }
}
