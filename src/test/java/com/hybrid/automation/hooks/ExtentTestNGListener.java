package com.hybrid.automation.hooks;

import com.hybrid.automation.base.DriverFactory;
import com.hybrid.automation.mobile.MobileDriverFactory;
import com.hybrid.automation.utils.ExtentReportManager;
import com.hybrid.automation.utils.ScreenshotUtil;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * TestNG listener ensuring standalone TestNG test suites (e.g., BookingApiTest, MobileAppTest)
 * also emit ExtentReports entries automatically.
 */
public class ExtentTestNGListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentReportManager.initReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReportManager.flushReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentReportManager.createTest(testName, description, Arrays.asList(result.getMethod().getGroups()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportManager.logPass("Test passed: " + result.getMethod().getMethodName());
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String base64 = null;
        if (DriverFactory.hasDriver()) {
            ScreenshotUtil.captureScreenshot(DriverFactory.getDriver(), result.getMethod().getMethodName());
            base64 = ScreenshotUtil.captureBase64(DriverFactory.getDriver());
        } else if (MobileDriverFactory.hasDriver()) {
            ScreenshotUtil.captureScreenshot(MobileDriverFactory.getDriver(), result.getMethod().getMethodName());
            base64 = ScreenshotUtil.captureBase64(MobileDriverFactory.getDriver());
        }
        ExtentReportManager.logFail(result.getMethod().getMethodName() + " failed", result.getThrowable(), base64);
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentReportManager.logSkip("Test skipped: " + result.getMethod().getMethodName());
        ExtentReportManager.removeTest();
    }
}
