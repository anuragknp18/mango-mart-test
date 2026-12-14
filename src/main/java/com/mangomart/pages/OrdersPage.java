package com.mangomart.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.mangomart.utils.MoneyUtils;
import com.mangomart.utils.WaitUtils;

public class OrdersPage extends BasePage {

    private static final By ORDER_IDS = By.xpath("//main//b[starts-with(normalize-space(), 'MM-')]");
    private static final By FIRST_ORDER_TOTAL = By.xpath("(//main//span[@class='status']/following-sibling::b)[1]");
    private static final By FIRST_ORDER_ITEMS = By.xpath(
            "(//main/div[contains(@class, 'card')])[1]//div[contains(@class, 'line')]/div[contains(@class, 'grow')]");
    private static final By FIRST_ORDER_SHIP_TO = By.xpath("(//main//div[starts-with(normalize-space(), 'Ship to:')])[1]");

    public OrdersPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "orders.html";
    }

    /** Order ids, newest first. */
    public List<String> orderIds() {
        WaitUtils.visible(driver, ORDER_IDS);
        List<String> ids = new ArrayList<>();
        for (WebElement element : driver.findElements(ORDER_IDS)) {
            ids.add(element.getText().trim());
        }
        return ids;
    }

    public int latestOrderTotal() {
        return MoneyUtils.parseRupees(text(FIRST_ORDER_TOTAL));
    }

    public List<String> latestOrderItemNames() {
        WaitUtils.visible(driver, FIRST_ORDER_ITEMS);
        List<String> names = new ArrayList<>();
        for (WebElement element : driver.findElements(FIRST_ORDER_ITEMS)) {
            names.add(element.getText().trim());
        }
        return names;
    }

    public String latestOrderShipTo() {
        return text(FIRST_ORDER_SHIP_TO);
    }
}
