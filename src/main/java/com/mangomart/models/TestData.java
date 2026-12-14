package com.mangomart.models;

import java.util.List;

/** Everything the tests need. One object = one test-data JSON file. */
public class TestData {
    public String generatedAt;
    public UserData user;
    public AddressData address;
    public PaymentData payment;
    public List<CartItem> cartItems;
    public ProfileUpdate profileUpdate;
    /** Filled in by the checkout test, used later by the order-history test. */
    public String placedOrderId;

    public TestData() { }
}
