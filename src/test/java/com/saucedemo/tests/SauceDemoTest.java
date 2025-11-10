package com.saucedemo.tests;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductsPage;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutPage;

public class SauceDemoTest extends BaseTest {

    private LoginPage loginPage;
    private ProductsPage productsPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    @BeforeMethod
    public void setUp() {
        setup();
        loginPage = new LoginPage(driver);
        productsPage = new ProductsPage(driver);
        cartPage = new CartPage(driver);
        checkoutPage = new CheckoutPage(driver);
    }

    @Test
    public void verifyPurchaseFlow() {
        try {
            loginPage.login("standard_user", "secret_sauce");
            Assert.assertEquals(productsPage.getTitle().trim(), "Products", "Products page not shown.");

            productsPage.addProductToCart();
            String cartCount = productsPage.getCartCount();
            Assert.assertTrue(!cartCount.equals("0"), "Cart count didn't update.");

            productsPage.openCart();
            Assert.assertTrue(cartPage.isItemInCart(), "No items in cart");

            cartPage.clickCheckout();
            checkoutPage.fillCheckoutInfo("Vishwajit", "Patil", "416408");
            checkoutPage.clickContinue();
            checkoutPage.clickFinish();

            Assert.assertEquals(checkoutPage.getCompleteText().trim(), "THANK YOU FOR YOUR ORDER", "Order not completed");
        } catch (AssertionError ae) {
            System.err.println("ASSERTION FAILED: " + ae.getMessage());
            throw ae;
        } catch (Exception e) {
            System.err.println("TEST ERROR: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @AfterMethod
    public void tearDownTest() {
        tearDown();
    }
}
