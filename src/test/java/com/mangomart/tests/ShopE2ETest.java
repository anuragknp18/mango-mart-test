package com.mangomart.tests;

import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.mangomart.models.CartItem;
import com.mangomart.models.TestData;
import com.mangomart.pages.AccountPage;
import com.mangomart.pages.CartPage;
import com.mangomart.pages.HomePage;
import com.mangomart.pages.LoginPage;
import com.mangomart.pages.OrdersPage;
import com.mangomart.pages.PaymentPage;
import com.mangomart.pages.ProductsPage;
import com.mangomart.pages.ProfilePage;
import com.mangomart.pages.SignupPage;
import com.mangomart.pages.SuccessPage;
import com.mangomart.utils.MoneyUtils;
import com.mangomart.utils.TestDataStore;
import com.mangomart.utils.WaitUtils;

/**
 * One customer's whole journey, in order, in ONE browser session.
 * (The shop keeps accounts in the browser, so the tests must share the session.)
 * Every value typed in comes from the random test-data JSON file.
 */
public class ShopE2ETest extends BaseTest {

    private HomePage home;
    private SignupPage signup;
    private LoginPage login;
    private ProductsPage products;
    private CartPage cart;
    private PaymentPage payment;
    private SuccessPage success;
    private OrdersPage orders;
    private AccountPage account;
    private ProfilePage profile;

    @BeforeClass
    public void setUp() {
        startBrowser();
        home = new HomePage(driver);
        signup = new SignupPage(driver);
        login = new LoginPage(driver);
        products = new ProductsPage(driver);
        cart = new CartPage(driver);
        payment = new PaymentPage(driver);
        success = new SuccessPage(driver);
        orders = new OrdersPage(driver);
        account = new AccountPage(driver);
        profile = new ProfilePage(driver);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        stopBrowser();
    }

    @Test
    public void homePageLoads() {
        home.open();
        Assert.assertTrue(home.heroTitle().contains("Fresh finds"), "Hero title missing");
        Assert.assertEquals(home.popularProductCount(), 4, "Home page should show 4 popular products");
        Assert.assertFalse(home.isLoggedIn(), "Nobody should be logged in at the start");
    }

    @Test(dependsOnMethods = "homePageLoads")
    public void signupWithRandomUser() {
        TestData td = data();
        signup.open();
        signup.signup(td.user);
        WaitUtils.urlContains(driver, "index.html");
        Assert.assertTrue(home.isLoggedIn(), "User should be logged in after signup");
        Assert.assertTrue(home.accountLinkText().contains(td.user.firstName()),
                "Header should show the first name " + td.user.firstName());
    }

    @Test(dependsOnMethods = "signupWithRandomUser")
    public void logoutAndLoginAgain() {
        TestData td = data();
        account.open();
        account.logout();
        WaitUtils.urlContains(driver, "index.html");
        Assert.assertFalse(home.isLoggedIn(), "User should be logged out");

        login.open();
        login.login(td.user.email, td.user.password);
        WaitUtils.urlContains(driver, "index.html");
        Assert.assertTrue(home.isLoggedIn(), "Login with the same random user should work");
    }

    @Test(dependsOnMethods = "logoutAndLoginAgain")
    public void addRandomProductsToCart() {
        TestData td = data();
        products.open();
        products.waitForProducts();
        int expectedPieces = 0;
        for (CartItem item : td.cartItems) {
            products.addToCart(item.productId, item.qty);
            expectedPieces += item.qty;
        }
        Assert.assertEquals(products.cartBadgeCount(), expectedPieces, "Cart badge should count every piece");
    }

    @Test(dependsOnMethods = "addRandomProductsToCart")
    public void cartShowsCorrectItemsAndTotals() {
        TestData td = data();
        cart.open();

        Map<String, Integer> shown = cart.itemsInCart();
        Assert.assertEquals(shown.size(), td.cartItems.size(), "Number of cart lines");
        for (CartItem item : td.cartItems) {
            Assert.assertEquals(shown.get(item.name), Integer.valueOf(item.qty), "Quantity of " + item.name);
        }

        int sub = MoneyUtils.subtotal(td.cartItems);
        Assert.assertEquals(cart.subtotal(), sub, "Subtotal");
        Assert.assertEquals(cart.delivery(), MoneyUtils.delivery(sub), "Delivery fee");
        Assert.assertEquals(cart.gst(), MoneyUtils.gst(sub), "GST");
        Assert.assertEquals(cart.total(), MoneyUtils.total(sub), "Total");
    }

    @Test(dependsOnMethods = "cartShowsCorrectItemsAndTotals")
    public void updateProfileWithRandomData() {
        TestData td = data();
        profile.open();
        profile.fillAndSave(td.profileUpdate);
        Assert.assertTrue(profile.toastText().contains("Profile saved"), "Save confirmation missing");

        driver.navigate().refresh();   // prove the data was really stored
        Assert.assertEquals(profile.nameValue(), td.profileUpdate.fullName);
        Assert.assertEquals(profile.phoneValue(), td.profileUpdate.phone);
        Assert.assertEquals(profile.addressValue(), td.profileUpdate.address);
        Assert.assertEquals(profile.cityValue(), td.profileUpdate.city);
        Assert.assertEquals(profile.pinValue(), td.profileUpdate.pin);
        Assert.assertTrue(profile.accountLinkText().contains(td.profileUpdate.firstName()),
                "Header should show the new first name");
    }

    @Test(dependsOnMethods = "updateProfileWithRandomData")
    public void checkoutWithFakePayment() {
        TestData td = data();
        int expectedTotal = MoneyUtils.total(MoneyUtils.subtotal(td.cartItems));

        cart.open();
        cart.proceedToPayment();
        WaitUtils.urlContains(driver, "payment.html");

        Assert.assertEquals(payment.total(), expectedTotal, "Total on the payment page");
        Assert.assertEquals(MoneyUtils.parseRupees(payment.payButtonText()), expectedTotal,
                "Amount on the Pay button");

        payment.fillDelivery(td.user.fullName, td.address);
        payment.fillPayment(td.payment);
        payment.clickPay();

        WaitUtils.urlContains(driver, "success.html");
        Assert.assertTrue(success.isOrderPlaced(), "Success heading missing");
        Assert.assertTrue(success.orderId().matches("MM-\\d{6}"), "Unexpected order id format");
        Assert.assertEquals(success.totalPaid(), expectedTotal, "Total shown on the success page");

        // remember the order id in the JSON file for the next tests
        td.placedOrderId = success.orderId();
        TestDataStore.save(td);
    }

    @Test(dependsOnMethods = "checkoutWithFakePayment")
    public void orderAppearsInOrderHistory() {
        TestData td = data();
        orders.open();

        Assert.assertEquals(orders.orderIds().get(0), td.placedOrderId, "Newest order should be first");
        Assert.assertEquals(orders.latestOrderTotal(), MoneyUtils.total(MoneyUtils.subtotal(td.cartItems)));

        List<String> names = orders.latestOrderItemNames();
        Assert.assertEquals(names.size(), td.cartItems.size(), "Number of items in the order");
        for (CartItem item : td.cartItems) {
            Assert.assertTrue(names.contains(item.name), "Order should contain " + item.name);
        }
        Assert.assertTrue(orders.latestOrderShipTo().contains(td.address.city), "Ship-to should contain the city");
        Assert.assertTrue(orders.latestOrderShipTo().contains(td.address.pin), "Ship-to should contain the PIN");
    }

    @Test(dependsOnMethods = "orderAppearsInOrderHistory")
    public void accountDashboardShowsOrderStats() {
        TestData td = data();
        account.open();
        Assert.assertEquals(account.greeting(), "Hi, " + td.profileUpdate.firstName());
        Assert.assertEquals(account.statValue("Orders placed"), "1");
        Assert.assertEquals(account.statValue("Items in cart"), "0", "Cart should be empty after paying");
        Assert.assertEquals(MoneyUtils.parseRupees(account.statValue("Total spent (fake)")),
                MoneyUtils.total(MoneyUtils.subtotal(td.cartItems)));
    }

    @Test(dependsOnMethods = "accountDashboardShowsOrderStats")
    public void changePasswordThenLoginWithNewOne() {
        TestData td = data();
        account.open();
        account.changePassword(td.user.password, td.user.newPassword);
        Assert.assertTrue(account.toastText().contains("Password updated"), "Confirmation missing");

        account.logout();
        WaitUtils.urlContains(driver, "index.html");

        login.open();
        login.login(td.user.email, td.user.password);   // old password must fail now
        Assert.assertEquals(login.errorMessage(), "Wrong email or password.");

        login.login(td.user.email, td.user.newPassword);
        WaitUtils.urlContains(driver, "index.html");
        Assert.assertTrue(home.isLoggedIn(), "New password should work");
    }

    @Test(dependsOnMethods = "changePasswordThenLoginWithNewOne")
    public void deleteAccountRemovesTheUser() {
        TestData td = data();
        account.open();
        account.deleteAccount();
        WaitUtils.urlContains(driver, "index.html");
        Assert.assertFalse(home.isLoggedIn(), "Deleted user should be logged out");

        login.open();
        login.login(td.user.email, td.user.newPassword);
        Assert.assertEquals(login.errorMessage(), "Wrong email or password.", "Deleted user must not be able to log in");
    }
}
