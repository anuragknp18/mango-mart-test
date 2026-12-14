package com.mangomart.tests;

import java.util.List;
import java.util.Locale;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.mangomart.models.Product;
import com.mangomart.models.TestData;
import com.mangomart.pages.AccountPage;
import com.mangomart.pages.CartPage;
import com.mangomart.pages.HomePage;
import com.mangomart.pages.LoginPage;
import com.mangomart.pages.PaymentPage;
import com.mangomart.pages.ProductsPage;
import com.mangomart.pages.SignupPage;
import com.mangomart.utils.ConfigReader;
import com.mangomart.utils.MoneyUtils;
import com.mangomart.utils.ProductCatalog;
import com.mangomart.utils.RandomDataGenerator;
import com.mangomart.utils.WaitUtils;

/** Validation and error messages. A brand-new browser is started for every test. */
public class NegativeTests extends BaseTest {

    private HomePage home;
    private SignupPage signup;
    private LoginPage login;
    private ProductsPage products;
    private CartPage cart;
    private PaymentPage payment;
    private AccountPage account;

    @BeforeMethod
    public void setUp() {
        startBrowser();
        home = new HomePage(driver);
        signup = new SignupPage(driver);
        login = new LoginPage(driver);
        products = new ProductsPage(driver);
        cart = new CartPage(driver);
        payment = new PaymentPage(driver);
        account = new AccountPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        stopBrowser();
    }

    // ---------- signup / login ----------

    @Test
    public void signupRejectsMismatchedPasswords() {
        TestData td = data();
        signup.open();
        signup.signup(td.user.fullName, td.user.email, td.user.password, td.user.wrongPassword);
        Assert.assertEquals(signup.errorMessage(), "Passwords do not match.");
    }

    @Test
    public void signupRejectsTooShortName() {
        TestData td = data();
        signup.open();
        signup.signup("A", td.user.email, td.user.password, td.user.password);
        Assert.assertEquals(signup.errorMessage(), "Please enter your name.");
    }

    @Test
    public void signupRejectsDuplicateEmail() {
        TestData td = data();
        signup.open();
        signup.signup(td.user);
        WaitUtils.urlContains(driver, "index.html");

        account.open();
        account.logout();
        WaitUtils.urlContains(driver, "index.html");

        signup.open();
        signup.signup(td.user);
        Assert.assertEquals(signup.errorMessage(), "An account with that email already exists.");
    }

    @Test
    public void loginFailsForUnknownUser() {
        TestData td = data();
        login.open();
        login.login(td.user.email, td.user.password);   // this user was never registered in this fresh browser
        Assert.assertEquals(login.errorMessage(), "Wrong email or password.");
    }

    @Test
    public void loginFailsWithWrongPassword() {
        TestData td = data();
        signup.open();
        signup.signup(td.user);
        WaitUtils.urlContains(driver, "index.html");
        account.open();
        account.logout();
        WaitUtils.urlContains(driver, "index.html");

        login.open();
        login.login(td.user.email, td.user.wrongPassword);
        Assert.assertEquals(login.errorMessage(), "Wrong email or password.");
    }

    @Test
    public void protectedPagesRedirectToLogin() {
        String[] protectedPages = {"payment.html", "orders.html", "account.html", "profile.html", "success.html"};
        for (String page : protectedPages) {
            driver.get(ConfigReader.baseUrl() + page);
            WaitUtils.urlContains(driver, "login.html");
            Assert.assertTrue(driver.getCurrentUrl().contains("login.html"), page + " should send you to the login page");
        }
    }

    // ---------- cart ----------

    @Test
    public void emptyCartShowsMessage() {
        cart.open();
        Assert.assertEquals(cart.emptyMessage(), "Your cart is empty.");
    }

    @Test
    public void deliveryFeeAppliesBelowThreshold() {
        Product cheap = ProductCatalog.byId(12);           // Coconut Water, 79
        products.open();
        products.addToCart(cheap.id(), 1);
        cart.open();
        cart.itemsInCart();                                // wait until the cart is drawn
        Assert.assertEquals(cart.delivery(), 49, "Orders below 999 pay 49 delivery");
        Assert.assertEquals(cart.total(), MoneyUtils.total(cheap.price()));
    }

    @Test
    public void deliveryIsFreeFromThreshold() {
        Product pricey = ProductCatalog.byId(1);           // Alphonso Mango Box, 599
        products.open();
        products.addToCart(pricey.id(), 2);                // 1198, above 999
        cart.open();
        cart.itemsInCart();
        Assert.assertEquals(cart.delivery(), 0, "Orders from 999 have free delivery");
        Assert.assertEquals(cart.total(), MoneyUtils.total(pricey.price() * 2));
    }

    // ---------- payment ----------

    @Test
    public void paymentRejectsShortCardNumber() {
        reachPaymentPage();
        TestData td = data();
        payment.fillDelivery(td.user.fullName, td.address);
        payment.fillCard("4242 4242", td.payment.expiry, td.payment.cvv);
        payment.clickPay();
        Assert.assertEquals(payment.errorMessage(), "Card number must be 16 digits.");
    }

    @Test
    public void paymentRejectsExpiredCard() {
        reachPaymentPage();
        TestData td = data();
        payment.fillDelivery(td.user.fullName, td.address);
        payment.fillCard(td.payment.cardNumber, "01/20", td.payment.cvv);
        payment.clickPay();
        Assert.assertEquals(payment.errorMessage(), "That card has expired.");
    }

    @Test
    public void paymentRejectsInvalidUpiId() {
        reachPaymentPage();
        TestData td = data();
        payment.fillDelivery(td.user.fullName, td.address);
        payment.fillUpi("not-a-upi-id");
        payment.clickPay();
        Assert.assertEquals(payment.errorMessage(), "Enter a UPI ID like name@bank.");
    }

    // ---------- products page ----------

    @Test
    public void searchShowsOnlyMatchingProducts() {
        Product chosen = ProductCatalog.ALL.get(RandomDataGenerator.between(0, ProductCatalog.ALL.size() - 1));
        String term = chosen.name().split(" ")[0].toLowerCase(Locale.ROOT);

        products.open();
        products.waitForProducts();
        products.search(term);

        List<String> shown = products.visibleProductNames();
        Assert.assertFalse(shown.isEmpty(), "Searching '" + term + "' should find something");
        Assert.assertTrue(shown.contains(chosen.name()), chosen.name() + " should be in the results");
        for (String name : shown) {
            Assert.assertTrue(name.toLowerCase(Locale.ROOT).contains(term), name + " does not match '" + term + "'");
        }
    }

    @Test
    public void searchWithNoMatchShowsEmptyState() {
        products.open();
        products.search("zzz" + RandomDataGenerator.between(100, 999));
        Assert.assertEquals(products.emptyMessage(), "Nothing matches that search.");
    }

    @Test
    public void categoryFilterShowsOnlyThatCategory() {
        String[] categories = {"Fruits", "Bakery", "Pantry", "Drinks"};
        String category = RandomDataGenerator.pick(categories);

        products.open();
        products.waitForProducts();
        products.selectCategory(category);

        List<String> shown = products.visibleProductNames();
        List<Product> expected = ProductCatalog.inCategory(category);
        Assert.assertEquals(shown.size(), expected.size(), "Number of " + category + " products");
        for (Product p : expected) {
            Assert.assertTrue(shown.contains(p.name()), p.name() + " should be listed under " + category);
        }
    }

    // ---------- helper ----------

    /** Signs up, puts one product in the cart and opens the payment page. */
    private void reachPaymentPage() {
        TestData td = data();
        signup.open();
        signup.signup(td.user);
        WaitUtils.urlContains(driver, "index.html");

        products.open();
        products.waitForProducts();
        products.addToCart(td.cartItems.get(0).productId, 1);

        payment.open();
    }
}
