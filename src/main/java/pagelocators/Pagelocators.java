
package pagelocators;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class Pagelocators {
    static WebElement element;

    // Initial dialog "OK" (cookie/disclaimer)
    public static WebElement okSubmit(WebDriver driver) {
        element = driver.findElement(By.xpath("//button[@type='submit']"));
        return element;
    }

    // Origin input
    public static WebElement fromInput(WebDriver driver) {
        element = driver.findElement(By.cssSelector("#origin span input.ui-autocomplete-input"));
        return element;
    }

    // Destination input
    public static WebElement toInput(WebDriver driver) {
        element = driver.findElement(By.xpath("//input[@role='searchbox' and contains(@class,'ui-autocomplete-input') and contains(@aria-label,'Enter To station')]"));
        return element;
    }

    // Date input
    public static WebElement dateInput(WebDriver driver) {
        element = driver.findElement(By.cssSelector("#jDate span input"));
        return element;
    }

    // Class dropdown trigger
    public static WebElement classDropdownTrigger(WebDriver driver) {
        element = driver.findElement(By.xpath("//div[contains(@class,'ui-dropdown') and contains(@class,'ui-widget')]//div[contains(@class,'ui-dropdown-trigger')]"));
        return element;
    }

    // Sleeper (SL) option
    public static WebElement sleeperOption(WebDriver driver) {
        element = driver.findElement(By.xpath("//li[@role='option' and @aria-label='Sleeper (SL)']"));
        return element;
    }

    // PWD concession label toggle
    public static WebElement pwdLabel(WebDriver driver) {
        element = driver.findElement(By.cssSelector("label[for='concessionBooking']"));
        return element;
    }

    // OK button inside PWD dialog
    public static WebElement okDialogButton(WebDriver driver) {
        element = driver.findElement(By.xpath("//button[.//span[normalize-space()='OK']]"));
        return element;
    }

    // Search button
    public static WebElement searchButton(WebDriver driver) {
        element = driver.findElement(By.xpath("//button[@type='submit']"));
        return element;
    }

    // Results header strong
    public static WebElement resultsHeaderStrong(WebDriver driver) {
        element = driver.findElement(By.xpath("//div[contains(@class,'tbis-div')]//div[contains(@class,'hidden-xs') and contains(@aria-label,'Result for')]/span/strong"));
        return element;
    }

    // Container of the train list (used for screenshot)
    public static WebElement listContainer(WebDriver driver) {
        element = driver.findElement(By.xpath("//*[@id='divMain']/div/app-train-list"));
        return element;
    }

    // Train cards
    public static List<WebElement> trainCards(WebDriver driver) {
        return driver.findElements(By.cssSelector("div.form-group.no-pad.col-xs-12.bull-back.border-all app-train-avl-enq"));
    }

    // Header container for "N Results"
    public static WebElement headerContainer(WebDriver driver) {
        return driver.findElement(By.xpath("//div[contains(@class,'tbis-div')]//div[contains(@class,'hidden-xs') and contains(@aria-label,'Result for')]/span"));
    }
}

