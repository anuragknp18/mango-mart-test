package com.mangomart.models;

/** Fake payment details. method is either "card" or "upi". */
public class PaymentData {
    public String method;
    public String cardNumber;
    public String expiry;
    public String cvv;
    public String upiId;

    public PaymentData() { }
}
