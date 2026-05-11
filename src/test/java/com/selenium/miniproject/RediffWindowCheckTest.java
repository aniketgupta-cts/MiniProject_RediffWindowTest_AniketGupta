package com.selenium.miniproject;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.io.FileHandler;
import org.testng.SkipException;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

public class RediffWindowCheckTest {

    /*
    * com.selenium.miniproject.RediffWindowCheckTest is used to test the Terms & Conditions Window is properly
    * working in both the Google Chrome and Microsoft Edge browsers or not
    * */

    private WebDriver driver;
    private String parentWindowHandle;
    private String childWindowHandle;
    private SoftAssert softAssert;

    /*
    * Browser Setup:
    * 1. Checks for the browser parameter
    * 2. Visits the Rediff Website
    * 3. Skips the advertisement and waits to redirect
    * 4. Implicit Wait is set
    * 5. Maximize the window
    * 6. Sets the parent window handle
    * */
    @Parameters("browserType")
    @BeforeClass
    public void driverSetup(String browserType){
        try{
            switch(browserType){
                case "chrome":
                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments("--headless=new");
                    driver = new ChromeDriver(chromeOptions);
                    break;
                case "edge":
                    EdgeOptions edgeOptions = new EdgeOptions();
                    edgeOptions.addArguments("--headless=new");
                    driver = new EdgeDriver(edgeOptions);
                    break;
                case "firefox":
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addArguments("--headless=new");
                    driver = new FirefoxDriver(firefoxOptions);
                    break;
                default: throw new Exception(browserType+ " Browser not found");
            }
            driver.manage().deleteAllCookies();
            driver.get("https://rediff.com");
            Thread.sleep(7000);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.manage().window().maximize();
        }catch (Exception e){
            System.out.println("================================================================");
            System.out.println(e.getMessage());
            System.out.println(browserType+" setup failed, check if browser is available or not");
            System.out.println("================================================================");
        }
    }

    // Initializing softAssert
    @BeforeClass
    public void setupSoftAssert() {
        softAssert = new SoftAssert();
    }
    // set parent window handle
    @BeforeClass
    public void setParentWindowHandle(){
        try{
            parentWindowHandle = driver.getWindowHandle();
        } catch (Exception _) {

        }
    }
    // check if driver is not null
    @BeforeMethod
    public void driverNotNull(){
        if(driver==null) throw new SkipException("Environment not ready");
    }
    // Asserting all soft asserts
    @AfterMethod
    public void assertAll() {
        softAssert.assertAll();
    }

    // Checks if the Create Account Page link is visible
    @Test
    public void createAccountLink_isVisible() throws IOException {
        boolean isVisible = driver.findElement(By.linkText("Create Account")).isDisplayed();
        takeScreenshot(driver,"createAccountLink_isVisible");
        softAssert.assertTrue(isVisible);
    }

    /*
    * Checks if the Create Account Page Link is clickable
    * and the create account page is opened
    * It depends on the createAccountLink_isVisible() test
    * */
    @Test(dependsOnMethods = "createAccountLink_isVisible")
    public void clickable_CreateAccountLink() throws IOException {
        driver.findElement(By.linkText("Create Account")).click();
        String page = "https://register.rediff.com/register/register.php?FormName=user_details";
        takeScreenshot(driver,"clickable_CreateAccountLink");
        softAssert.assertEquals(driver.getCurrentUrl(), page);
    }

    // Counts the number of links from the create account page
    @Test(dependsOnMethods = "clickable_CreateAccountLink")
    public void countLinks(){
        List<WebElement> links = driver.findElements(By.xpath("//a[starts-with(@href,'http')]"));
        int number_of_links = links.size();
        System.out.println();
        Map<String,String> print = new HashMap<>();
        print.put("Number of links",""+number_of_links);
        for(WebElement webElement:links){
            String href = webElement.getAttribute("href");
            String title = webElement.getAttribute("title");
            print.put(title,href);
        }
        System.out.println(print);
    }

    // Checks if the Terms & Condition text is visible
    @Test(dependsOnMethods = "clickable_CreateAccountLink")
    public void termsAndCondition_isVisible(){
        boolean isVisible = driver.findElement(By.xpath("//p[@class='tnc']/a")).isDisplayed();
        softAssert.assertTrue(isVisible);
    }

    // Clicks on Terms & Condition and verifies a new window is opened
    @Test(dependsOnMethods = "clickable_CreateAccountLink")
    public void termsAndCondition_isClickable(){
        WebElement element = driver.findElement(By.linkText("terms and conditions"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();",element);
        Set<String> windowHandles = driver.getWindowHandles();
        for(String handle:windowHandles){
            if(handle.equals(parentWindowHandle)) continue;
            childWindowHandle = handle;
        }
        System.out.println();
        softAssert.assertEquals(windowHandles.size(),2);
    }

    // Validates the title of the Terms & Condition Window
    @Test(dependsOnMethods = "termsAndCondition_isClickable")
    public void validate_ChildWindowTermsConditionTitle() throws IOException {
        driver.switchTo().window(childWindowHandle);
        driver.manage().window().maximize();
        takeScreenshot(driver,"validate_ChildWindowTermsConditionTitle");
        softAssert.assertEquals(driver.getTitle(),"Terms and Conditions");
    }

    // Takes a screenshot
    public static void takeScreenshot(WebDriver driver, String screenshotName) throws IOException {

        TakesScreenshot screenshot = (TakesScreenshot)driver;
        File sourceScreenshotPath = screenshot.getScreenshotAs(OutputType.FILE);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS").format(new Date());

        String targetPath = System.getProperty("user.dir") + "\\" + "target" + "\\" + screenshotName + "_" + timestamp + ".png";
        File destinationScreenshotPath = new File(targetPath);
        FileHandler.copy(sourceScreenshotPath, destinationScreenshotPath);
    }

    // Closing script
    @AfterClass(alwaysRun = true)
    public void closeTest() {
        if (driver != null) {
            try {
                driver.quit(); // quit ALREADY closes all windows
            } catch (Exception ignored) {}
        }
    }
}
