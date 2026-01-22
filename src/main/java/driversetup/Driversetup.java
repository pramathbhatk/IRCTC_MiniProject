
// driversetup/Driversetup.java
package driversetup;

import java.time.Duration;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;

public class Driversetup {
    static WebDriver driver;
    static String baseUrl = "https://www.irctc.co.in/";

    public static WebDriver getWebDriver(String browser) {
        if ("edge".equalsIgnoreCase(browser)) {
            try {
                // Try WDM (will fail if network blocks the CDN)
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--disable-notifications");
                driver = new EdgeDriver(options);
            } catch (Exception e) {
                System.err.println("[WDM] Edge setup failed: " + e.getMessage());
                // Fallback to local driver path
                Path local = Paths.get("drivers", "edge", "msedgedriver.exe");
                System.setProperty("webdriver.edge.driver", local.toAbsolutePath().toString());
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--disable-notifications");
                driver = new EdgeDriver(options);
            }
        } else if ("chrome".equalsIgnoreCase(browser)) {
            try {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--disable-notifications");
                driver = new ChromeDriver(options);
            } catch (Exception e) {
                System.err.println("[WDM] Chrome setup failed, trying native Selenium Manager: " + e.getMessage());
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--disable-notifications");
                driver = new ChromeDriver(options); // Selenium Manager will attempt download
            }
        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(baseUrl);
        return driver;
    }

    public static void driverClose() {
        if (driver != null) driver.quit();
    }
}
