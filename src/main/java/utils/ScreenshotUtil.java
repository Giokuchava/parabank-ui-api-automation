package utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility for capturing screenshots and attaching them to Allure reports.
 */
public class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "target/screenshots";

    private ScreenshotUtil() {}

    /**
     * Captures a screenshot and attaches it to the Allure report.
     *
     * @param driver WebDriver instance
     * @param name   Name for the screenshot
     */
    public static void captureAndAttach(WebDriver driver, String name) {
        if (driver == null) return;
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, new ByteArrayInputStream(screenshot));
            saveToFile(screenshot, name);
        } catch (Exception e) {
            log.error("Failed to capture screenshot: {}", e.getMessage());
        }
    }

    private static void saveToFile(byte[] screenshot, String name) {
        try {
            Path dir = Paths.get(SCREENSHOT_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = name.replaceAll("\\s+", "_") + "_" + timestamp + ".png";
            Path filePath = dir.resolve(fileName);
            Files.write(filePath, screenshot);
            log.info("Screenshot saved: {}", filePath);
        } catch (IOException e) {
            log.error("Could not save screenshot to file: {}", e.getMessage());
        }
    }
}