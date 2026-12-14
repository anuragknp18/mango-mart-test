package com.mangomart.utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtils {

    private ScreenshotUtils() { }

    /** Saves a PNG to target/screenshots and returns its path (or null if it could not be taken). */
    public static Path capture(WebDriver driver, String name) {
        if (driver == null) {
            return null;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            Path file = dir.resolve(name + "_" + stamp + ".png");
            Files.write(file, png);
            return file;
        } catch (Exception e) {
            System.err.println("Could not take screenshot: " + e.getMessage());
            return null;
        }
    }
}
