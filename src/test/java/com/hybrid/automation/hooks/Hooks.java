package com.hybrid.automation.hooks;

import com.hybrid.automation.base.DriverFactory;
import com.hybrid.automation.mobile.MobileDriverFactory;
import com.hybrid.automation.utils.ConfigReader;
import com.hybrid.automation.utils.ExtentReportManager;
import com.hybrid.automation.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Cucumber lifecycle hooks for Extent Reporting, WebDriver/Appium initialization & teardown,
 * failure screenshot capture, and API test data cleanup.
 */
public class Hooks {

    private static final Logger LOGGER = LogManager.getLogger(Hooks.class);
    private final ScenarioContext context;

    public Hooks(ScenarioContext context) {
        this.context = context;
    }

    @BeforeAll
    public static void beforeAll() {
        ExtentReportManager.initReports();
    }

    @AfterAll
    public static void afterAll() {
        ExtentReportManager.flushReports();
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        LOGGER.info("Starting scenario: {} | Tags: {}", scenario.getName(), scenario.getSourceTagNames());
        ExtentReportManager.createTest(
                scenario.getName(),
                "Tags: " + String.join(", ", scenario.getSourceTagNames()),
                scenario.getSourceTagNames()
        );
    }

    @Before(value = "@ui", order = 1)
    public void beforeUiScenario() {
        DriverFactory.initDriver();
        ExtentReportManager.logInfo("Initialized WebDriver for browser: " + ConfigReader.get("web.browser"));
    }

    @Before(value = "@mobile", order = 1)
    public void beforeMobileScenario() {
        MobileDriverFactory.initDriver();
        ExtentReportManager.logInfo("Initialized Appium AndroidDriver for device: " + ConfigReader.get("mobile.device.name"));
    }

    @After(value = "@api", order = 2)
    public void afterApiScenario() {
        if (context.getCreatedBookingId() > 0 && !context.isBookingDeleted()) {
            String token = context.getAuthToken() != null
                    ? context.getAuthToken()
                    : context.getBookingApiClient().getValidAuthToken();
            context.getBookingApiClient().safeDeleteBooking(context.getCreatedBookingId(), token);
        }
    }

    @After(value = "@ui", order = 1)
    public void afterUiScenario(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverFactory.hasDriver()
                    && Boolean.parseBoolean(ConfigReader.getOrDefault("screenshot.on.failure", "true"))) {
                WebDriver driver = DriverFactory.getDriver();
                ScreenshotUtil.captureScreenshot(driver, scenario.getName());
                byte[] bytes = ScreenshotUtil.captureBytes(driver);
                if (bytes.length > 0) {
                    scenario.attach(bytes, "image/png", "Failure Screenshot");
                }
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }

    @After(value = "@mobile", order = 1)
    public void afterMobileScenario(Scenario scenario) {
        try {
            if (scenario.isFailed() && MobileDriverFactory.hasDriver()
                    && Boolean.parseBoolean(ConfigReader.getOrDefault("screenshot.on.failure", "true"))) {
                WebDriver driver = MobileDriverFactory.getDriver();
                ScreenshotUtil.captureScreenshot(driver, scenario.getName());
                byte[] bytes = ScreenshotUtil.captureBytes(driver);
                if (bytes.length > 0) {
                    scenario.attach(bytes, "image/png", "Mobile Failure Screenshot");
                }
            }
        } finally {
            MobileDriverFactory.quitDriver();
        }
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                String base64 = null;
                if (DriverFactory.hasDriver()) {
                    base64 = ScreenshotUtil.captureBase64(DriverFactory.getDriver());
                } else if (MobileDriverFactory.hasDriver()) {
                    base64 = ScreenshotUtil.captureBase64(MobileDriverFactory.getDriver());
                }
                Throwable error = CucumberErrorListener.consumeLastError();
                ExtentReportManager.logFail("Scenario failed: " + scenario.getName(), error, base64);
                LOGGER.error("Scenario FAILED: {}", scenario.getName());
            } else if ("SKIPPED".equalsIgnoreCase(scenario.getStatus().name())) {
                ExtentReportManager.logSkip("Scenario skipped: " + scenario.getName());
                LOGGER.warn("Scenario SKIPPED: {}", scenario.getName());
            } else {
                ExtentReportManager.logPass("Scenario passed: " + scenario.getName());
                LOGGER.info("Scenario PASSED: {}", scenario.getName());
            }
        } finally {
            ExtentReportManager.removeTest();
        }
    }
}
