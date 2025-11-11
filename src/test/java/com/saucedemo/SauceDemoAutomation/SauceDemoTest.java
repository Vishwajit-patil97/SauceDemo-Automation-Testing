package com.saucedemo.SauceDemoAutomation;

import com.saucedemo.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class SauceDemoTest extends BaseTest {

    @BeforeMethod
    public void launchBrowser() {
        setup(); // initializes driver and opens https://www.saucedemo.com/
    }

    @AfterMethod
    public void closeBrowser() {
        tearDown();
    }

    @Test
    public void testLoginAndAddToCart() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Login
        WebElement username = wait.until(ExpectedConditions.elementToBeClickable(By.id("user-name")));
        username.sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Verify Products page
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("title")));
        Assert.assertEquals(title.getText().trim(), "Products", "Login failed or Products page not visible");

        // Add first product to cart (safer locator)
        WebElement addBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("(//button[contains(text(),'Add to cart')])[1]"))
        );
        addBtn.click();

        // Wait briefly for cart badge presence (use presenceOfElementLocated, not only visibility)
        boolean badgeAppeared = false;
        try {
            wait.withTimeout(Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(By.className("shopping_cart_badge")));
            badgeAppeared = true;
        } catch (Exception ignored) {
            // badge didn't appear within 5s — we will fallback to checking elements directly
        }

        String cartCount = "0";
        if (badgeAppeared) {
            // safe get
            WebElement badge = driver.findElement(By.className("shopping_cart_badge"));
            cartCount = badge.getText().trim();
        } else {
            // fallback: check if element exists at all
            int size = driver.findElements(By.className("shopping_cart_badge")).size();
            if (size > 0) {
                cartCount = driver.findElement(By.className("shopping_cart_badge")).getText().trim();
            } else {
                // final fallback: try reading cart link text or show helpful debug info
                System.out.println("⚠️ shopping_cart_badge not found after click. Checking cart link...");
                // cart icon exists, but badge may be absent when zero
                int items = 0;
                try {
                    // sometimes site shows badge only after certain actions; check cart page
                    driver.findElement(By.className("shopping_cart_link")).click();
                    items = driver.findElements(By.className("cart_item")).size();
                    // return to products
                    driver.navigate().back();
                } catch (Exception e) {
                    // ignore
                }
                cartCount = String.valueOf(items);
            }
        }

        // Assert at least one item in cart
        try {
            Assert.assertEquals(cartCount, "1", "Cart count mismatch after adding product. Detected: " + cartCount);
            System.out.println("✅ Cart count is 1. Test passed.");
        } catch (AssertionError ae) {
            // take screenshot for debugging
            String shot = takeScreenshot("ADD_TO_CART_FAIL");
            System.err.println("❌ Assertion failed: " + ae.getMessage());
            System.err.println("Screenshot saved to: " + shot);
            throw ae;
        }
    }

    // small helper to save screenshot (returns path) - uses driver from BaseTest
    private String takeScreenshot(String prefix) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String ts = java.time.LocalDateTime.now().toString().replaceAll("[:.]", "_");
            Path destDir = Path.of("target", "screenshots");
            Files.createDirectories(destDir);
            Path dest = destDir.resolve(prefix + "_" + ts + ".png");
            Files.copy(src.toPath(), dest);
            return dest.toAbsolutePath().toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
