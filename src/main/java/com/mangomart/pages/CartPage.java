package com.mangomart.pages;

import java.util.LinkedHashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.mangomart.utils.WaitUtils;

public class CartPage extends BasePage {

    private static final By CART_ROWS = By.cssSelector("main .line");
    private static final By EMPTY_MESSAGE = By.cssSelector("main .empty p");
    private static final By PROCEED = By.cssSelector("main a[href='payment.html']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "cart.html";
    }

    /** Product name -> quantity, in the order shown on the page. */
    public Map<String, Integer> itemsInCart() {
        WaitUtils.visible(driver, CART_ROWS);
        Map<String, Integer> items = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(CART_ROWS)) {
            String name = row.findElement(By.cssSelector(".grow b")).getText().trim();
            int qty = Integer.parseInt(row.findElement(By.cssSelector(".qty b")).getText().trim());
            items.put(name, qty);
        }
        return items;
    }

    public int subtotal() { return summaryAmount("Subtotal"); }

    public int delivery() { return summaryAmount("Delivery"); }

    public int gst() { return summaryAmount("GST (5%)"); }

    public int total() { return summaryAmount("Total"); }

    public String emptyMessage() {
        return text(EMPTY_MESSAGE);
    }

    public void increaseQuantity(int productId) {
        click(By.cssSelector("button[data-qty='" + productId + "'][data-d='1']"));
    }

    public void removeItem(int productId) {
        click(By.cssSelector("button[data-rm='" + productId + "']"));
    }

    public void proceedToPayment() {
        click(PROCEED);
    }
}
