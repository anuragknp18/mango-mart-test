package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.utils.WaitUtils;

public class HomePage extends BasePage {

    private static final By HERO_TITLE = By.cssSelector(".hero h1");
    private static final By PRODUCT_CARDS = By.cssSelector("main .prod");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "index.html";
    }

    public String heroTitle() {
        return text(HERO_TITLE);
    }

    public int popularProductCount() {
        WaitUtils.visible(driver, PRODUCT_CARDS);
        return driver.findElements(PRODUCT_CARDS).size();
    }
}
