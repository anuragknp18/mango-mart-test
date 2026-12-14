package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.models.ProfileUpdate;

public class ProfilePage extends BasePage {

    private static final By NAME = By.name("name");
    private static final By PHONE = By.name("phone");
    private static final By ADDRESS = By.name("address");
    private static final By CITY = By.name("city");
    private static final By PIN = By.name("pin");
    private static final By SAVE = By.cssSelector("#form button.btn");

    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "profile.html";
    }

    public void fillAndSave(ProfileUpdate p) {
        type(NAME, p.fullName);
        type(PHONE, p.phone);
        type(ADDRESS, p.address);
        type(CITY, p.city);
        type(PIN, p.pin);
        click(SAVE);
    }

    public String nameValue() { return value(NAME); }

    public String phoneValue() { return value(PHONE); }

    public String addressValue() { return value(ADDRESS); }

    public String cityValue() { return value(CITY); }

    public String pinValue() { return value(PIN); }
}
