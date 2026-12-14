package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.models.UserData;

public class SignupPage extends BasePage {

    private static final By NAME = By.name("name");
    private static final By EMAIL = By.name("email");
    private static final By PASSWORD = By.name("password");
    private static final By CONFIRM = By.name("confirm");
    private static final By SUBMIT = By.cssSelector("#form button.btn");

    public SignupPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "signup.html";
    }

    public void signup(UserData user) {
        signup(user.fullName, user.email, user.password, user.password);
    }

    public void signup(String fullName, String email, String password, String confirmPassword) {
        type(NAME, fullName);
        type(EMAIL, email);
        type(PASSWORD, password);
        type(CONFIRM, confirmPassword);
        click(SUBMIT);
    }
}
