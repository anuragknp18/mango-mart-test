package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.utils.WaitUtils;

public class AccountPage extends BasePage {

    private static final By GREETING = By.cssSelector("main h1");
    private static final By OLD_PASSWORD = By.name("old");
    private static final By NEW_PASSWORD = By.name("nw");
    private static final By UPDATE_PASSWORD = By.cssSelector("#pwform button.btn");
    private static final By LOGOUT = By.id("logout");
    private static final By DELETE = By.id("delete");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "account.html";
    }

    /** For example "Hi, Aarav". */
    public String greeting() {
        return text(GREETING);
    }

    /** Value of one of the three stat boxes: "Orders placed", "Total spent (fake)" or "Items in cart". */
    public String statValue(String label) {
        return text(By.xpath("//div[contains(@class, 'stat')][span[normalize-space()='" + label + "']]/b"));
    }

    public void changePassword(String oldPassword, String newPassword) {
        type(OLD_PASSWORD, oldPassword);
        type(NEW_PASSWORD, newPassword);
        click(UPDATE_PASSWORD);
    }

    public void logout() {
        click(LOGOUT);
    }

    /** Needs two clicks: the first one only asks "Click again to confirm". */
    public void deleteAccount() {
        click(DELETE);
        WaitUtils.textPresent(driver, DELETE, "Click again to confirm");
        click(DELETE);
    }
}
