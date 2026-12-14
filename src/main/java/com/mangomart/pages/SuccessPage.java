package com.mangomart.pages;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.utils.MoneyUtils;

/** "Order placed!" page shown after the fake payment. */
public class SuccessPage extends BasePage {

    private static final By HEADING = By.cssSelector("main h1");
    private static final By ORDER_BLOCK = By.xpath("//p[b[starts-with(normalize-space(), 'Order MM-')]]");

    public SuccessPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "success.html";
    }

    public boolean isOrderPlaced() {
        return text(HEADING).equals("Order placed!");
    }

    /** For example "MM-482913". */
    public String orderId() {
        Matcher m = Pattern.compile("MM-\\d{6}").matcher(text(ORDER_BLOCK));
        if (!m.find()) {
            throw new IllegalStateException("No order id found on the success page");
        }
        return m.group();
    }

    public int totalPaid() {
        Matcher m = Pattern.compile("Total paid \\(fake\\):[^0-9]*([0-9,]+)").matcher(text(ORDER_BLOCK));
        if (!m.find()) {
            throw new IllegalStateException("No total found on the success page");
        }
        return MoneyUtils.parseRupees(m.group(1));
    }
}
