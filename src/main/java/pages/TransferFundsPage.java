package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the Transfer Funds page.
 *
 * KNOWN PARABANK BEHAVIOURS:
 *  - Empty amount  → server crash: "An internal error has occurred"
 *  - Zero  amount  → accepted, shows "Transfer Complete!"
 *  - Transfer can take 20-30 seconds on the demo server
 */
public class TransferFundsPage extends BasePage {

    private static final By AMOUNT_INPUT    = By.id("amount");
    private static final By FROM_ACCOUNT    = By.id("fromAccountId");
    private static final By TO_ACCOUNT      = By.id("toAccountId");
    private static final By TRANSFER_BUTTON = By.xpath("//input[@value='Transfer']");
    private static final By SUCCESS_HEADER  = By.xpath("//h1[contains(text(),'Transfer Complete')]");
    private static final By SERVER_ERROR    = By.xpath(
            "//p[contains(text(),'internal error')] | //h1[contains(text(),'Error')]");

    private static final int TRANSFER_WAIT  = 40;

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter transfer amount: {amount}")
    public TransferFundsPage enterAmount(String amount) {
        WebElement el = waitForElement(AMOUNT_INPUT);
        el.clear();
        el.sendKeys(amount);
        return this;
    }

    @Step("Select from account by index: {index}")
    public TransferFundsPage selectFromAccount(int index) {
        Select s = new Select(waitForElement(FROM_ACCOUNT));
        s.selectByIndex(Math.min(index, s.getOptions().size() - 1));
        return this;
    }

    @Step("Select to account by index: {index}")
    public TransferFundsPage selectToAccount(int index) {
        Select s = new Select(waitForElement(TO_ACCOUNT));
        s.selectByIndex(Math.min(index, s.getOptions().size() - 1));
        return this;
    }

    public int getAvailableAccountCount() {
        return new Select(waitForElement(FROM_ACCOUNT)).getOptions().size();
    }

    @Step("Click Transfer button")
    public TransferFundsPage clickTransfer() {
        click(waitForElement(TRANSFER_BUTTON));
        return this;
    }

    @Step("Verify transfer was successful")
    public boolean isTransferSuccessful() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(TRANSFER_WAIT))
                    .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_HEADER));
            return true;
        } catch (Exception e) {
            log.warn("Transfer Complete header not found after {}s", TRANSFER_WAIT);
            return false;
        }
    }

    public boolean isServerErrorDisplayed() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(SERVER_ERROR));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the full text of the rightPanel after transfer completes.
     * Does NOT look for a specific paragraph — grabs everything visible
     * so assertions are never dependent on exact ParaBank wording.
     */
    public String getSuccessMessage() {
        // Wait for the success header first
        try {
            new WebDriverWait(driver, Duration.ofSeconds(TRANSFER_WAIT))
                    .until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_HEADER));
        } catch (Exception ignored) {}

        // Return full rightPanel text — contains h1 + all paragraphs
        try {
            String text = driver.findElement(By.id("rightPanel")).getText().trim();
            log.info("Transfer result panel text: [{}]", text);
            return text;
        } catch (Exception e) {
            // Last resort — full page body text
            try {
                return driver.findElement(By.tagName("body")).getText().trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }
}