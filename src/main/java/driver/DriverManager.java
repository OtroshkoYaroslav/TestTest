package driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class DriverManager {
    private static final Logger logger = LoggerFactory.getLogger(DriverManager.class);
    private static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static ThreadLocal<WebDriverWait> waitThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static WebDriverWait getWait() {
        return waitThreadLocal.get();
    }

    public static void initializeDriver() {
        String browser = System.getProperty("browser", "chrome");
        WebDriver driver = createDriver(browser);
        
        driverThreadLocal.set(driver);
        waitThreadLocal.set(new WebDriverWait(driver, Duration.ofSeconds(10)));
        
        logger.info("Driver initialized for browser: {}", browser);
    }

    private static WebDriver createDriver(String browser) {
        if ("chrome".equalsIgnoreCase(browser)) {
            return createChromeDriver();
        }
        throw new IllegalArgumentException("Unsupported browser: " + browser + ". Only Chrome is supported.");
    }

    private static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        
        return new ChromeDriver(options);
    }


    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            waitThreadLocal.remove();
            logger.info("Driver closed successfully");
        }
    }

    public static void navigateTo(String url) {
        getDriver().get(url);
        logger.info("Navigated to: {}", url);
    }

    public static void maximizeWindow() {
        getDriver().manage().window().maximize();
        logger.info("Window maximized");
    }

    public static String getTitle() {
        return getDriver().getTitle();
    }
}
