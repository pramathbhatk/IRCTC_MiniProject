
package ScreenShot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotsCapture {

    public static int flag = 1;

    public static Path screenShotTestCase(WebDriver driver) {
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of("reports", "screenshots");
            Files.createDirectories(dir);
            Path out = dir.resolve("fullpage" + flag + ".png");
            Files.write(out, bytes);
            flag++;
            return out;
        } catch (IOException e) {
            throw new RuntimeException("Failed to capture screenshot", e);
        }
    }
}
