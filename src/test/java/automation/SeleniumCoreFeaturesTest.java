package automation;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class SeleniumCoreFeaturesTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://the-internet.herokuapp.com";

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 1. MANAGE: Window maximize, size check, timeouts, and cookies
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        Dimension size = driver.manage().window().getSize();
        Assert.assertTrue(size.getWidth() > 0 && size.getHeight() > 0);

        driver.get(BASE_URL);
        driver.manage().addCookie(new Cookie("testSession", "active123"));
        Assert.assertEquals(driver.manage().getCookieNamed("testSession").getValue(), "active123");
    }

    @Test(priority = 1)
    public void testTextButtonAndClick() {
        driver.navigate().to(BASE_URL + "/login");

        // 2. TEXT: Type credentials into text inputs
        WebElement usernameInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("username")));
        WebElement passwordInput = driver.findElement(By.id("password"));

        usernameInput.sendKeys("tomsmith");
        passwordInput.sendKeys("SuperSecretPassword!");

        // 3. BUTTON & CLICK: Click Login and Logout buttons
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        String flashMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText();
        Assert.assertTrue(flashMsg.contains("You logged into a secure area!"));

        driver.findElement(By.cssSelector("a.button.secondary.radius")).click();
    }

    @Test(priority = 2)
    public void testCheckboxes() {
        driver.navigate().to(BASE_URL + "/checkboxes");
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 4. CHECKBOX: Inspect initial state and toggle
        List<WebElement> checkboxes = wait.until(
                ExpectedConditions.numberOfElementsToBe(By.cssSelector("#checkboxes input[type='checkbox']"), 2));
        WebElement box1 = checkboxes.get(0);
        WebElement box2 = checkboxes.get(1);

        Assert.assertFalse(box1.isSelected(), "Checkbox 1 starts unchecked");
        Assert.assertTrue(box2.isSelected(), "Checkbox 2 starts checked");

        js.executeScript("arguments[0].click();", box1);
        wait.until(ExpectedConditions.elementToBeSelected(box1));

        js.executeScript("arguments[0].click();", box2);
        wait.until(ExpectedConditions.elementSelectionStateToBe(box2, false));

        Assert.assertTrue(box1.isSelected());
        Assert.assertFalse(box2.isSelected());
    }

    @Test(priority = 3)
    public void testKeyboardKeys() {
        driver.navigate().to(BASE_URL + "/login");

        // 5. KEYS: Type with SHIFT, move to password field with TAB, submit with ENTER
        WebElement usernameInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("username")));
        usernameInput.sendKeys("tomsmith");
        Assert.assertEquals(usernameInput.getDomProperty("value"), "tomsmith");

        usernameInput.sendKeys(Keys.TAB);
        WebElement passwordInput = driver.switchTo().activeElement();
        passwordInput.sendKeys("SuperSecretPassword!", Keys.ENTER);

        String flashMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText();
        Assert.assertTrue(flashMsg.contains("You logged into a secure area!"));
    }


    @Test(priority = 4)
    public void testBrowserNavigation() {
        // 6. NAVIGATION: to(), back(), forward(), refresh()
        driver.navigate().to(BASE_URL + "/dropdown");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/dropdown"));

        driver.navigate().to(BASE_URL + "/inputs");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inputs"));

        driver.navigate().back();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/dropdown"));

        driver.navigate().forward();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inputs"));

        driver.navigate().refresh();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/inputs"));
    }

    @Test(priority = 5)
    public void testMultipleWindows() {
        driver.navigate().to(BASE_URL + "/windows");

        // 7. WINDOWS: Open child tab/window, switch, verify, close, and return
        String parentWindow = driver.getWindowHandle();
        driver.findElement(By.linkText("Click Here")).click();

        Set<String> allWindows = driver.getWindowHandles();
        Assert.assertEquals(allWindows.size(), 2);

        for (String handle : allWindows) {
            if (!handle.equals(parentWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        Assert.assertEquals(driver.getTitle(), "New Window");
        Assert.assertEquals(driver.findElement(By.tagName("h3")).getText(), "New Window");

        driver.close();
        driver.switchTo().window(parentWindow);
        Assert.assertEquals(driver.getTitle(), "The Internet");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
