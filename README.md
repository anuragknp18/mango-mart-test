# Mango Mart: Selenium (Java) test automation

UI tests for the Mango Mart demo shop.
Java 17 · Selenium 4 · TestNG · Maven · Page Object Model · random test data stored in JSON.

## What you need
- JDK 17 or newer (`java -version`)
- Maven 3.9+ (`mvn -v`)
- Google Chrome (Selenium Manager downloads the matching driver by itself)

## Run
```bash
mvn clean test                        # runs everything in Chrome
mvn clean test -Dheadless=true        # no browser window
mvn clean test -Dbrowser=firefox      # chrome | firefox | edge
mvn clean test -Dbase.url=file:///C:/path/to/mango-mart/    # test a local copy of the site
```
Defaults live in `src/test/resources/config.properties`. Anything there can be overridden with `-Dkey=value`.

## How the test data works
1. On the first request in a run, `TestDataStore` asks `TestDataFactory` to build **random** data
   (user, password, address, card or UPI, 2 to 4 random products with quantities, new profile details).
2. That data is written to `test-data/testdata.json`.
3. Every test **reads its values back from that JSON file**. The file is the single source of truth.
4. Tests may add to it. The checkout test saves `placedOrderId`, and the order-history test reads it.

Useful switches:

| Setting | Effect |
|---|---|
| `-Dtestdata.reuse=true` | Reuse the existing JSON file instead of generating new data |
| `-Drandom.seed=123` | Same "random" data on every run (handy to reproduce a failure) |
| `-Dtestdata.path=...` | Use another JSON file |

After a failed run, open `test-data/testdata.json` to see exactly which data was used.
Screenshots of failed tests are saved to `target/screenshots/`.

## Project layout
```
src/main/java/com/mangomart/
  utils/    ConfigReader, DriverFactory, WaitUtils, ScreenshotUtils,
            JsonUtils, RandomDataGenerator, TestDataFactory, TestDataStore,
            ProductCatalog, MoneyUtils
  models/   TestData, UserData, AddressData, PaymentData, CartItem, ProfileUpdate, Product
  pages/    BasePage + one class per page (Home, Products, Signup, Login, Cart,
            Payment, Success, Orders, Account, Profile)
src/test/java/com/mangomart/tests/
  ShopE2ETest.java   one customer journey, 11 ordered tests, one browser session
  NegativeTests.java 15 validation tests, fresh browser for each
  BaseTest.java, TestListener.java
src/test/resources/config.properties
testng.xml
```

## Why two test classes?
The shop stores accounts in the browser (localStorage). A new browser knows no accounts.
- `ShopE2ETest` keeps ONE browser for the whole journey: signup, logout, login, cart, profile, fake payment, orders, change password, delete account. Tests depend on each other with `dependsOnMethods`.
- `NegativeTests` starts a clean browser for every test, so tests never affect each other.

## Rules used in the code
- Explicit waits only (`WaitUtils`). No `Thread.sleep`, no implicit wait.
- Locators live in the page classes, assertions live in the tests.
- Prices are calculated by `MoneyUtils` with the same rules as the site
  (delivery 49 below 999, GST 5%), so totals are checked against an independent calculation.
- The card numbers used are public test numbers, not real cards. The shop's payment is fake anyway.
