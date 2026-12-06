package com.hybrid.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

/**
 * Thread-safe ExtentReports 5 manager generating timestamped Spark HTML reports
 * with execution summaries, tags, failure exception details, and embedded screenshots.
 */
public final class ExtentReportManager {

    private static final Logger LOGGER = LogManager.getLogger(ExtentReportManager.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final ThreadLocal<ExtentTest> TEST_THREAD_LOCAL = new ThreadLocal<>();

    private static ExtentReports extentReports;
    private static Path reportPath;

    private ExtentReportManager() {
        // Utility class
    }

    public static synchronized void initReports() {
        if (extentReports != null) {
            return;
        }
        try {
            Path reportsDir = ConfigReader.getPath("reports.dir");
            Files.createDirectories(reportsDir);

            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            reportPath = reportsDir.resolve("ExtentReport_" + timestamp + ".html");

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath.toFile());
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle(ConfigReader.getOrDefault("extent.report.title", "Hybrid Test Automation Report"));
            sparkReporter.config().setReportName(ConfigReader.getOrDefault("extent.report.name", "Automation Execution Summary"));
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
            sparkReporter.config().setEncoding("UTF-8");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Framework", "Hybrid UI + API + Mobile Automation");
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
            extentReports.setSystemInfo("Browser", ConfigReader.getOrDefault("web.browser", "chrome"));
            extentReports.setSystemInfo("Web AUT", ConfigReader.getOrDefault("web.base.url", ""));
            extentReports.setSystemInfo("API AUT", ConfigReader.getOrDefault("api.base.url", ""));

            LOGGER.info("Initialized Extent Reports at: {}", reportPath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize Extent Reports directory.", e);
        }
    }

    public static ExtentTest createTest(String testName, String description, Collection<String> tags) {
        initReports();
        ExtentTest test = extentReports.createTest(testName, description == null ? "" : description);
        if (tags != null && !tags.isEmpty()) {
            test.assignCategory(tags.toArray(String[]::new));
        }
        TEST_THREAD_LOCAL.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST_THREAD_LOCAL.get();
    }

    public static void logInfo(String message) {
        ExtentTest test = TEST_THREAD_LOCAL.get();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    public static void logPass(String message) {
        ExtentTest test = TEST_THREAD_LOCAL.get();
        if (test != null) {
            test.pass(message);
        }
    }

    public static void logSkip(String message) {
        ExtentTest test = TEST_THREAD_LOCAL.get();
        if (test != null) {
            test.skip(message);
        }
    }

    public static void logFail(String message, Throwable throwable, String base64Screenshot) {
        ExtentTest test = TEST_THREAD_LOCAL.get();
        if (test == null) {
            return;
        }
        if (throwable != null) {
            test.fail(throwable);
        } else {
            test.fail(message);
        }
        if (base64Screenshot != null && !base64Screenshot.isBlank()) {
            test.fail("Failure Screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
        }
    }

    public static void removeTest() {
        TEST_THREAD_LOCAL.remove();
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            LOGGER.info("Extent Report generated: {}", reportPath);
        }
    }

    public static Path getReportPath() {
        return reportPath;
    }
}
