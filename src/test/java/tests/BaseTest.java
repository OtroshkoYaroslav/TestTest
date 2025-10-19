package tests;

import driver.DriverManager;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseTest {
    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);

    @BeforeMethod
    public void setUp() {
        logger.info("Setting up test environment");
        DriverManager.initializeDriver();
        DriverManager.maximizeWindow();
    }

    @AfterMethod
    public void tearDown() {
        logger.info("Tearing down test environment");
        DriverManager.quitDriver();
    }
}
