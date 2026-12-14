package com.mangomart.utils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.mangomart.models.AddressData;
import com.mangomart.models.CartItem;
import com.mangomart.models.PaymentData;
import com.mangomart.models.Product;
import com.mangomart.models.ProfileUpdate;
import com.mangomart.models.TestData;
import com.mangomart.models.UserData;

/** Builds one complete random TestData object. */
public final class TestDataFactory {

    private TestDataFactory() { }

    public static TestData generate() {
        TestData data = new TestData();
        data.generatedAt = Instant.now().toString();

        // user
        String first = RandomDataGenerator.firstName();
        String last = RandomDataGenerator.lastName();
        data.user = new UserData();
        data.user.fullName = first + " " + last;
        data.user.email = RandomDataGenerator.email(first, last);
        data.user.password = RandomDataGenerator.password();
        data.user.newPassword = differentPassword(data.user.password);
        data.user.wrongPassword = differentPassword(data.user.password);

        // delivery address for checkout
        data.address = new AddressData();
        data.address.address = RandomDataGenerator.streetAddress();
        data.address.city = RandomDataGenerator.city();
        data.address.pin = RandomDataGenerator.pin();

        // payment: card or UPI, picked at random
        data.payment = new PaymentData();
        data.payment.method = RandomDataGenerator.between(0, 1) == 0 ? "card" : "upi";
        data.payment.cardNumber = RandomDataGenerator.cardNumber();
        data.payment.expiry = RandomDataGenerator.cardExpiry();
        data.payment.cvv = RandomDataGenerator.cvv();
        data.payment.upiId = RandomDataGenerator.upiId(first);

        // 2 to 4 different products, 1 to 3 pieces each
        List<Product> products = RandomDataGenerator.pickSome(ProductCatalog.ALL, RandomDataGenerator.between(2, 4));
        data.cartItems = new ArrayList<>();
        for (Product product : products) {
            data.cartItems.add(new CartItem(product, RandomDataGenerator.between(1, 3)));
        }

        // new details for the profile-update test
        data.profileUpdate = new ProfileUpdate();
        data.profileUpdate.fullName = RandomDataGenerator.firstName() + " " + RandomDataGenerator.lastName();
        data.profileUpdate.phone = RandomDataGenerator.phone();
        data.profileUpdate.address = RandomDataGenerator.streetAddress();
        data.profileUpdate.city = RandomDataGenerator.city();
        data.profileUpdate.pin = RandomDataGenerator.pin();

        return data;
    }

    private static String differentPassword(String notThis) {
        String candidate = RandomDataGenerator.password();
        while (candidate.equals(notThis)) {
            candidate = RandomDataGenerator.password();
        }
        return candidate;
    }
}
