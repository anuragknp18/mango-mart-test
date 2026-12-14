package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.mangomart.utils.ConfigReader;
import com.mangomart.utils.MoneyUtils;
import com.mangomart.utils.WaitUtils;

/** Things every page of the shop has: the header, the toast message and the red error line. */
public abstract class BasePage {

    private static final By HEADER_LOGO = By.cssSelector(".nav .logo");
    private static final By CART_BADGE = By.cssSelector(".nav .badge");
    private static final By ACCOUNT_LINK = By.cssSelector(".nav .right a[href='account.html']");
    private static final By TOAST = By.id("toast");
    private static final By ERROR_LINE = By.id("err");

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    /** File name of the page, for example "cart.html". */
    protected abstract String path();

    public void open() {
        driver.get(ConfigReader.baseUrl() + path());
        WaitUtils.visible(driver, HEADER_LOGO);   // header is drawn by JavaScript, so wait for it
    }

    // ---------- small helpers for the page classes ----------

    protected void click(By by) {
        WaitUtils.clickable(driver, by).click();
    }

    /** Clears the field first, then types. */
    protected void type(By by, String text) {
        WebElement element = WaitUtils.visible(driver, by);
        element.clear();
        element.sendKeys(text);
    }

    protected String text(By by) {
        return WaitUtils.visible(driver, by).getText().trim();
    }

    protected String value(By by) {
        String v = WaitUtils.visible(driver, by).getDomProperty("value");
        return v == null ? "" : v;
    }

    /** Reads a row of the order summary (Subtotal, Delivery, GST (5%), Total). "Free" counts as 0. */
    protected int summaryAmount(String label) {
        By row = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' sum ')]"
                + "/span[normalize-space()='" + label + "']/following-sibling::span");
        String shown = text(row);
        return shown.equalsIgnoreCase("Free") ? 0 : MoneyUtils.parseRupees(shown);
    }

    // ---------- header ----------

    public boolean isLoggedIn() {
        WaitUtils.visible(driver, HEADER_LOGO);
        return !driver.findElements(ACCOUNT_LINK).isEmpty();
    }

    public String accountLinkText() {
        return text(ACCOUNT_LINK);
    }

    public int cartBadgeCount() {
        return Integer.parseInt(text(CART_BADGE));
    }

    /** The small black message at the bottom of the screen. */
    public String toastText() {
        return text(TOAST);
    }

    /** Waits until the red error line has some text, then returns it. */
    public String errorMessage() {
        return WaitUtils.until(driver, d -> {
            String shown = d.findElement(ERROR_LINE).getText().trim();
            return shown.isEmpty() ? null : shown;
        });
    }
}
