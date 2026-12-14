package com.mangomart.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.mangomart.utils.WaitUtils;

public class ProductsPage extends BasePage {

    private static final By SEARCH_BOX = By.id("q");
    private static final By PRODUCT_NAMES = By.cssSelector("#grid .prod h3");
    private static final By EMPTY_MESSAGE = By.cssSelector("#grid .empty");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "products.html";
    }

    public void search(String text) {
        type(SEARCH_BOX, text);
    }

    public void selectCategory(String category) {
        click(By.cssSelector(".chip[data-cat='" + category + "']"));
    }

    /** Clicks "Add to cart" for the given product id, the given number of times. */
    public void addToCart(int productId, int times) {
        By button = By.cssSelector("button[data-add='" + productId + "']");
        for (int i = 0; i < times; i++) {
            click(button);
        }
    }

    /** Names of the products that are currently shown in the grid. */
    public List<String> visibleProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement element : driver.findElements(PRODUCT_NAMES)) {
            names.add(element.getText().trim());
        }
        return names;
    }

    /** The "nothing found" box has an emoji line on top, so only the last line (the message) is returned. */
    public String emptyMessage() {
        String[] lines = text(EMPTY_MESSAGE).split("\\R");
        return lines[lines.length - 1].trim();
    }

    /** Waits until at least one product card is on the page. */
    public void waitForProducts() {
        WaitUtils.visible(driver, PRODUCT_NAMES);
    }
}
