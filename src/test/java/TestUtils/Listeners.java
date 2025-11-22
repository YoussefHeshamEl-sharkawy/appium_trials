package TestUtils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;

public class Listeners extends BaseTest implements ITestListener {
    ExtentTest test;
    ExtentReports extent = extentReporterNG.getReporterObject();
    private static final Logger logger = LogManager.getLogger(Listeners.class);

    @Override
    public void onStart(ITestContext context) {
        logger.info("========================================");
        logger.info("TEST SUITE STARTED: " + context.getName());
        logger.info("========================================");
    }

    @Override
    public void onTestStart(ITestResult result){
        // Get both class name and test method name
        String className = result.getTestClass().getName();
        String methodName = result.getMethod().getMethodName();

        // Create test with class name + method name
        test = extent.createTest(className + " :: " + methodName);
        BaseTest.extentTest.set(test);

        logger.info(">>> TEST STARTED: " + className + " :: " + methodName);
        test.log(Status.INFO, "Test execution started");
    }

    @Override
    public void onTestSuccess(ITestResult result){
        test.log(Status.PASS, "<b>TEST PASSED</b>");
        logger.info("<<< TEST PASSED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result){
        test.log(Status.FAIL, "<b>TEST FAILED</b>");
        test.log(Status.FAIL, "Error: " + result.getThrowable().getMessage());
        test.log(Status.FAIL, result.getThrowable());

        logger.error("<<< TEST FAILED: " + result.getMethod().getMethodName());
        logger.error("Error: " + result.getThrowable().getMessage());

        // Capture screenshot on failure
        try {
            AndroidDriver driver = (AndroidDriver) result.getTestClass()
                    .getRealClass().getField("driver").get(result.getInstance());

            String screenshotPath = takeScreenshot(result.getMethod().getMethodName(), driver);
            test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
            logger.info("Screenshot captured: " + screenshotPath);
        } catch (Exception e) {
            logger.error("Could not capture screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result){
        test.log(Status.SKIP, "<b>TEST SKIPPED</b>");
        test.log(Status.SKIP, "Reason: " + result.getThrowable());
        logger.warn("<<< TEST SKIPPED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context){
        logger.info("========================================");
        logger.info("TEST SUITE FINISHED: " + context.getName());
        logger.info("Total Tests: " + context.getAllTestMethods().length);
        logger.info("Passed: " + context.getPassedTests().size());
        logger.info("Failed: " + context.getFailedTests().size());
        logger.info("Skipped: " + context.getSkippedTests().size());
        logger.info("========================================");

        extent.flush();
    }

    private String takeScreenshot(String testName, AndroidDriver driver) throws IOException {
        String path = System.getProperty("user.dir") + "/reports/screenshots/" +
                testName + "_" + System.currentTimeMillis() + ".png";

        new File(System.getProperty("user.dir") + "/reports/screenshots/").mkdirs();

        File screenshot = ((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
        org.apache.commons.io.FileUtils.copyFile(screenshot, new File(path));

        return path;
    }
}