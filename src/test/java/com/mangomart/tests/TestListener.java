package com.mangomart.tests;

import java.nio.file.Path;

import org.testng.ITestListener;
import org.testng.ITestResult;

import com.mangomart.utils.DriverFactory;
import com.mangomart.utils.ScreenshotUtils;
import com.mangomart.utils.TestDataStore;

/** Prints where the test data lives and saves a screenshot when a test fails. */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        Path shot = ScreenshotUtils.capture(DriverFactory.getDriver(), result.getName());
        System.err.println("FAILED: " + result.getName()
                + (shot != null ? "  (screenshot: " + shot + ")" : "")
                + "  (test data: " + TestDataStore.path().toAbsolutePath() + ")");
    }
}
