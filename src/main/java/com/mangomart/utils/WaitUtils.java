package com.mangomart.utils;

import java.time.Duration;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Explicit waits only. No Thread.sleep and no implicit waits. */
public final class WaitUtils {

    private WaitUtils() { }

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout.seconds", 10)));
    }

    public static WebElement visible(WebDriver driver, By by) {
        return wait(driver).until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static WebElement clickable(WebDriver driver, By by) {
        return wait(driver).until(ExpectedConditions.elementToBeClickable(by));
    }

    public static boolean urlContains(WebDriver driver, String part) {
        return wait(driver).until(ExpectedConditions.urlContains(part));
    }

    public static boolean textPresent(WebDriver driver, By by, String text) {
        return wait(driver).until(ExpectedConditions.textToBePresentInElementLocated(by, text));
    }

    /** Waits until the function returns something that is not null / not false. */
    public static <T> T until(WebDriver driver, Function<WebDriver, T> condition) {
        return wait(driver).until(condition);
    }
}
