package testBase;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

public class BaseClass {

    // Declared static so ExtentReportManager can access the active driver in captureScreen()
    public static WebDriver driver;
    public Logger logger;
    public Properties p;

    @BeforeClass(groups = {"Sanity", "Regression", "Master", "Datadriven"})
    @Parameters({"os", "browser"})
    public void setup(String os, String br) throws IOException {
        // 1. Initialize Log4j2 logger
        logger = LogManager.getLogger(this.getClass());

        // 2. Load configrid.properties
        FileReader file = new FileReader("./src/test/resource/configrid.properties");
        p = new Properties();
        p.load(file);

        logger.info("OS: " + os + " | Launching browser: " + br);

        if (p.getProperty("execution_env").equalsIgnoreCase("remote")) {
            DesiredCapabilities capabilities = new DesiredCapabilities();

            // OS
            if (os.equalsIgnoreCase("windows")) {
                capabilities.setPlatform(Platform.WIN11);
            } else if (os.equalsIgnoreCase("linux")) {
                capabilities.setPlatform(Platform.LINUX);
            } else if (os.equalsIgnoreCase("mac")) {
                capabilities.setPlatform(Platform.MAC);
            } else {
                System.out.println("No matching OS: " + os);
                return;
            }

            // Browser
            switch (br.toLowerCase()) {
                case "chrome":  capabilities.setBrowserName("chrome"); break;
                case "edge":    capabilities.setBrowserName("MicrosoftEdge"); break;
                case "firefox": capabilities.setBrowserName("firefox"); break;
                default:
                    System.out.println("No matching browser: " + br);
                    return;
            }

            // Connect to Selenium Grid running on localhost:4444
            driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"), capabilities);
        }
        else if (p.getProperty("execution_env").equalsIgnoreCase("local")) {
            switch (br.toLowerCase()) {
                case "chrome":  driver = new ChromeDriver(); break;
                case "edge":    driver = new EdgeDriver(); break;
                case "firefox": driver = new FirefoxDriver(); break;
                default:
                    logger.error("Invalid browser name: " + br);
                    throw new IllegalArgumentException("Invalid browser: " + br);
            }
        }

        // 3. Configure browser and open OpenCart app URL
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();

        String appUrl = p.getProperty("appURL");
        driver.get(appUrl);
        logger.info("Opened URL: " + appUrl);
    }

    @AfterClass(groups = {"Sanity", "Regression", "Master", "Datadriven"})
    public void tearDown() {
        logger.info("Closing browser...");
        if (driver != null) {
            driver.quit();
        }
    }

    // Generates a unique email for account registration tests
    public String randomEmail() {
        return "user_" + UUID.randomUUID().toString().substring(0, 6) + "@testmail.com";
    }

    // Captures screenshot on test failure and returns its full path for ExtentReportManager
    public String captureScreen(String tname) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());

        TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
        File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

        // Ensure ./screenshots directory exists
        File screenshotDir = new File(System.getProperty("user.dir") + "\\screenshots");
        if (!screenshotDir.exists()) {
            screenshotDir.mkdirs();
        }

        String targetFilePath = System.getProperty("user.dir") + "\\screenshots\\" + tname + "_" + timeStamp + ".png";
        File targetFile = new File(targetFilePath);

        sourceFile.renameTo(targetFile);
        return targetFilePath;
    }
}