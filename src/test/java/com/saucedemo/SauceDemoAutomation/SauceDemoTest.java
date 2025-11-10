package com.saucedemo.SauceDemoAutomation;

import com.saucedemo.base.BaseTest;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SauceDemoTest extends BaseTest {

    @Test
    public void testLoginAndAddToCart() {
        // Step 1: Enter username
        driver.findElement(By.id("user-name")).sendKeys("standard_user");

        // Step 2: Enter password
        driver.findElement(By.id("password")).sendKeys("secret_sauce");

        // Step 3: Click Login button
        driver.findElement(By.id("login-button")).click();

        // Step 4: Verify that products page is displayed
        String title = driver.findElement(By.className("title")).getText();
        Assert.assertEquals(title, "Products", "Login failed!");

        // Step 5: Add first item to cart
        driver.findElement(By.xpath("(//button[text()='Add to cart'])[1]")).click();

        // Step 6: Verify the cart icon shows 1 item
        String cartCount = driver.findElement(By.className("shopping_cart_badge")).getText();
        
        Assert.assertEquals(cartCount, "1", "Cart count mismatch!");
    
    }
}