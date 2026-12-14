package com.mangomart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.mangomart.models.AddressData;
import com.mangomart.models.PaymentData;

/** The FAKE payment page. */
public class PaymentPage extends BasePage {

    private static final By NAME = By.name("name");
    private static final By ADDRESS = By.name("address");
    private static final By CITY = By.name("city");
    private static final By PIN = By.name("pin");
    private static final By CARD_NUMBER = By.name("card");
    private static final By CARD_EXPIRY = By.name("exp");
    private static final By CARD_CVV = By.name("cvv");
    private static final By UPI_ID = By.name("upi");
    private static final By PAY_BUTTON = By.id("paybtn");

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "payment.html";
    }

    public void fillDelivery(String fullName, AddressData address) {
        type(NAME, fullName);
        type(ADDRESS, address.address);
        type(CITY, address.city);
        type(PIN, address.pin);
    }

    public void fillCard(String number, String expiry, String cvv) {
        click(By.cssSelector("[data-method='card']"));
        type(CARD_NUMBER, number);
        type(CARD_EXPIRY, expiry.replaceAll("[^0-9]", ""));   // the page adds the "/" itself
        type(CARD_CVV, cvv);
    }

    public void fillUpi(String upiId) {
        click(By.cssSelector("[data-method='upi']"));
        type(UPI_ID, upiId);
    }

    /** Fills card or UPI details depending on payment.method. */
    public void fillPayment(PaymentData payment) {
        if ("upi".equals(payment.method)) {
            fillUpi(payment.upiId);
        } else {
            fillCard(payment.cardNumber, payment.expiry, payment.cvv);
        }
    }

    public void clickPay() {
        click(PAY_BUTTON);
    }

    /** For example "Pay 1,571 (fake)". */
    public String payButtonText() {
        return text(PAY_BUTTON);
    }

    public int subtotal() { return summaryAmount("Subtotal"); }

    public int total() { return summaryAmount("Total"); }
}
