
package home;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import reporting.ExtentManager;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.*;

import ScreenShot.ScreenshotsCapture;
import driversetup.Driversetup;
import excel.Excelvals;
import pagelocators.Pagelocators;

public class Home {

    public static void main(String[] args) throws IOException, InterruptedException {
    	

    	 ExtentReports extent = ExtentManager.getInstance();
    	 ExtentTest test = extent.createTest("IRCTC Search Flow");
     try {
        WebDriver driver = Driversetup.getWebDriver("edge");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        test.info("Browser launched and navigated to IRCTC");

        // Read From/To from Excel
        Map<String, String> st = Excelvals.getStations();
        String fromQuery  = st.get("fromQuery");   // e.g., "Hyd"
        String fromOption = st.get("fromOption");  // e.g., "HYDERABAD DECAN - HYB"
        String toQuery    = st.get("toQuery");     // e.g., "Pune"
        String toOption   = st.get("toOption");    // e.g., "PUNE JN - PUNE"
        test.info("Data loaded: From=" + fromOption + ", To=" + toOption);
        
        
        // Initial OK/submit (cookie/disclaimer)
        wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.okSubmit(driver))).click();
        test.pass("Clicked disclaimer OK");
        
        // ---- FROM ----
        WebElement fromInput = wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.fromInput(driver)));
        fromInput.click();
        fromInput.clear();
        fromInput.sendKeys(fromQuery);
        test.info("Entered FROM query: " + fromQuery);

        String fromListId = fromInput.getAttribute("aria-controls");
        WebElement fromListBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(fromListId)));
        List<WebElement> fromItems = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector("ul#" + fromListId + " li")));
        WebElement fromTarget = fromItems.stream()
                .filter(li -> li.getText().trim().equalsIgnoreCase(fromOption))
                .findFirst()
                .orElseGet(() -> fromItems.stream()
                        .filter(li -> li.getText().trim().toUpperCase().contains(fromOption.toUpperCase()))
                        .findFirst().orElse(null));
        if (fromTarget == null) throw new IllegalStateException("From suggestion not found: " + fromOption);
        fromTarget.click();
        test.pass("Selected FROM station: " + fromOption);

        // ---- TO ----
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.toInput(driver)));
        toInput.click();
        toInput.clear();
        toInput.sendKeys(toQuery);
        test.info("Entered TO query: " + toQuery);

        String toListId = toInput.getAttribute("aria-controls");
        WebElement toListBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(toListId)));
        List<WebElement> toItems = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector("ul#" + toListId + " li")));
        WebElement toTarget = toItems.stream()
                .filter(li -> li.getText().trim().equalsIgnoreCase(toOption))
                .findFirst()
                .orElseGet(() -> toItems.stream()
                        .filter(li -> li.getText().trim().toUpperCase().contains(toOption.toUpperCase()))
                        .findFirst().orElse(null));
        if (toTarget == null) throw new IllegalStateException("To suggestion not found: " + toOption);
        toTarget.click();
        test.pass("Selected TO station: " + toOption);

        // Screenshot after station selection
        ScreenshotsCapture.screenShotTestCase(driver);
        test.info("Screenshot captured after station selection");

        // ---- DATE (today + 4 days) ----
        WebElement dateInput = wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.dateInput(driver)));
        dateInput.click();

        LocalDate today = LocalDate.now();
        LocalDate target = today.plusDays(3);
        String targetMonthFull = target.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String targetYear = String.valueOf(target.getYear());
        String targetDay = String.valueOf(target.getDayOfMonth());

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui-datepicker.ui-widget")));
        WebElement monthElem = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui-datepicker span.ui-datepicker-month")));
        WebElement yearElem  = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui-datepicker span.ui-datepicker-year")));

        String currentMonth = monthElem.getText().trim();
        String currentYear  = yearElem.getText().trim();

        while (!(currentMonth.equalsIgnoreCase(targetMonthFull) && currentYear.equals(targetYear))) {
            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("div.ui-datepicker a.ui-datepicker-next"))).click();
            monthElem = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui-datepicker span.ui-datepicker-month")));
            yearElem  = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui-datepicker span.ui-datepicker-year")));
            currentMonth = monthElem.getText().trim();
            currentYear  = yearElem.getText().trim();
        }

        WebElement dayAnchor = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ui-datepicker')]//table[contains(@class,'ui-datepicker-calendar')]" +
                         "//td[not(contains(@class,'ui-datepicker-other-month'))]/a[normalize-space()='" + targetDay + "']")));
        dayAnchor.click();
        test.pass("Selected journey date: " + target);

        // ---- Class dropdown: Sleeper (SL) ----
        wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.classDropdownTrigger(driver))).click();
        wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.sleeperOption(driver))).click();

        // ---- PWD concession dialog ----
       wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.pwdLabel(driver))).click();
        //Thread.sleep(5000);
        wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.okDialogButton(driver))).click();
        test.pass("Selected Sleeper class and handled PWD dialog");
        //ScreenshotsCapture.screenShotTestCase(driver);

        // ---- Search ----
        //Thread.sleep(5000);
        wait.until(ExpectedConditions.elementToBeClickable(Pagelocators.searchButton(driver))).click();
        test.info("Clicked Search button");
        

        // Wait for results page/cards
        String prevUrl = driver.getCurrentUrl();
        wait.until(d -> !d.getCurrentUrl().equals(prevUrl)
                || !Pagelocators.trainCards(driver).isEmpty());

        // ---- Basic verification & listing ----
        WebElement headerStrong = wait.until(ExpectedConditions.visibilityOf(Pagelocators.resultsHeaderStrong(driver)));
        String headerText = headerStrong.getText().replaceAll("\\s+", " ").trim();
        System.out.println("Header: " + headerText);

        WebElement headerContainer = Pagelocators.headerContainer(driver);
        Matcher m = Pattern.compile("(\\d+)\\s+Results").matcher(headerContainer.getText().replaceAll("\\s+", " ").trim());
        int reportedCount = m.find() ? Integer.parseInt(m.group(1)) : -1;

        List<WebElement> cards = Pagelocators.trainCards(driver);
        if (reportedCount != -1 && cards.size() != reportedCount) {
            System.out.println("Note: Header count (" + reportedCount + ") != actual cards (" + cards.size() + ")");
        }
        System.out.println("Total trains available: " + cards.size());
        test.pass("Search results loaded. Total trains: " + cards.size());
        for (WebElement card : cards) {
            String trainTitle = card.findElement(By.cssSelector(".train-heading strong")).getText().replaceAll("\\s+", " ").trim();
            System.out.println("Train: " + trainTitle);
            test.info("Train: " + trainTitle);
            
        }
        

        // Screenshot of the list container
        WebElement listContainer = Pagelocators.listContainer(driver);
        File src = listContainer.getScreenshotAs(OutputType.FILE);
        File out = new File("reports/screenshots/train_list.png");
        out.getParentFile().mkdirs();
        src.renameTo(out);

          test.info("Train list screenshot saved");

            test.pass("IRCTC flow completed successfully");
     } 
     catch (Exception e) {
         test.fail("Test failed: " + e.getMessage());
     } finally {
         Driversetup.driverClose();
         extent.flush(); // Write HTML report
     }

        // Quit
        Driversetup.driverClose();
    }
}
