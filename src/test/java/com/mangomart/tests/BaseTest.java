package com.mangomart.tests;

import org.openqa.selenium.WebDriver;

import com.mangomart.models.TestData;
import com.mangomart.utils.DriverFactory;
import com.mangomart.utils.TestDataStore;

/** Shared helpers for test classes. Each test class decides when to start and stop the browser. */
public abstract class BaseTest {

    protected WebDriver driver;

    protected void startBrowser() {
        driver = DriverFactory.start();
    }

    protected void stopBrowser() {
        DriverFactory.quit();
        driver = null;
    }

    /** Test data, freshly read from the JSON file. */
    protected TestData data() {
        return TestDataStore.get();
    }
}
