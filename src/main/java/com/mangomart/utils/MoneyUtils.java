package com.mangomart.utils;

import java.util.List;

import com.mangomart.models.CartItem;

/** Price maths. Mirrors the rules of the website so tests can predict the totals. */
public final class MoneyUtils {

    private MoneyUtils() { }

    /** "₹1,414" becomes 1414. */
    public static int parseRupees(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        return Integer.parseInt(digits);
    }

    public static int subtotal(List<CartItem> items) {
        int sum = 0;
        for (CartItem item : items) {
            sum += item.price * item.qty;
        }
        return sum;
    }

    /** Free delivery from 999 upwards (and for an empty cart), otherwise 49. */
    public static int delivery(int subtotal) {
        return (subtotal == 0 || subtotal >= 999) ? 0 : 49;
    }

    /** GST is 5% of the subtotal, rounded to the nearest rupee. */
    public static int gst(int subtotal) {
        return (int) Math.round(subtotal * 0.05);
    }

    public static int total(int subtotal) {
        return subtotal + delivery(subtotal) + gst(subtotal);
    }
}
