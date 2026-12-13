package com.automation.listeners;

import com.automation.core.DriverManager;
import com.automation.utils.LogUtils;
import com.automation.utils.SlackReporter;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TestListener implements ITestListener {
    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;
    private long startTime;
    private final AtomicInteger bugCounter = new AtomicInteger(1);
    private final List<String> createdBugLinks = new ArrayList<>();

    @Override
    public void onStart(ITestContext context) {
        startTime = System.currentTimeMillis();
        LogUtils.info("========== START TEST SUITE: " + context.getName() + " ==========");
    }

    @Override
    public void onTestStart(ITestResult result) {
        LogUtils.info("========== START  TEST: " + result.getName() + " ==========");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        passed++;
        LogUtils.info("========== RESULT [PASS]: " + result.getName() + " ==========");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        failed++;
        Throwable throwable = result.getThrowable();
        String errorMessage = (throwable != null) ? throwable.getMessage() : "Unknown reason";
        LogUtils.error("========== RESULT [FAIL]: " + result.getName() + " | Reason: " + errorMessage + " ==========");

        // Get Stack Trace
        StringWriter sw = new StringWriter();
        if (throwable != null) {
            throwable.printStackTrace(new PrintWriter(sw));
        }

        // Capture Selenium screenshot via DriverManager (if driver is open)
        byte[] screenshotBytes = null;
        try {
            WebDriver driver = DriverManager.getDriver();
            if (driver != null) {
                screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Failure Screenshot - " + result.getName(), new ByteArrayInputStream(screenshotBytes));
            }
        } catch (Exception e) {
            LogUtils.warn("Can't capture screenshoot: " + e.getMessage());
        }

        // Create Bug ID and post to #bugs channel on Slack
        String testName = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String bugId = String.format("BUG-%s-%02d", datePart, bugCounter.getAndIncrement());

        String bugUrl = SlackReporter.createBugTicket(bugId, testName, description, errorMessage, sw.toString(), screenshotBytes);
        String displayTitle = (description != null && !description.isBlank()) ? description : testName;
        createdBugLinks.add("• <" + bugUrl + "|" + bugId + ">: " + displayTitle);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        skipped++;
        LogUtils.warn("========== RESULT [SKIP]: " + result.getName() + " ==========");
    }

    @Override
    public void onFinish(ITestContext context) {
        long durationSec = (System.currentTimeMillis() - startTime) / 1000;
        String summary = String.join("\n", createdBugLinks);
        SlackReporter.sendSummaryReport(passed, failed, skipped, durationSec, summary);
        LogUtils.info("========== FINISH TEST SUITE | Passed: " + passed + " | Failed: " + failed + " | Skipped: " + skipped + " ==========");
    }
}
