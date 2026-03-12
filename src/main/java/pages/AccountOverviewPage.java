package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object for Account Overview page (post-login home).
 * All nav links use By locators (re-found on each click) to avoid StaleElementReferenceException.
 */
public class AccountOverviewPage extends BasePage {

    @FindBy(xpath = "//h1[contains(text(),'Accounts Overview')]")
    private WebElement pageHeader;

    @FindBy(xpath = "//table[@id='accountTable']//tr[not(@class='header')]//a")
    private List<WebElement> accountLinks;

    @FindBy(xpath = "//td[@id='totalBalance']")
    private WebElement totalBalance;

    // Always re-find nav links — never stored as fields to avoid stale refs
    private static final By OPEN_NEW_ACCOUNT  = By.linkText("Open New Account");
    private static final By TRANSFER_FUNDS    = By.linkText("Transfer Funds");
    private static final By LOG_OUT           = By.linkText("Log Out");

    public AccountOverviewPage(WebDriver driver) {
        super(driver);
    }

    @Step("Verify Account Overview page is displayed")
    public boolean isPageDisplayed() {
        return isVisible(pageHeader);
    }

    public String getPageHeaderText() {
        return getText(pageHeader);
    }

    public int getAccountCount() {
        return accountLinks.size();
    }

    public String getFirstAccountNumber() {
        if (accountLinks.isEmpty()) return "";
        return getText(accountLinks.get(0));
    }

    public String getTotalBalance() {
        return getText(totalBalance);
    }

    @Step("Navigate to Open New Account")
    public OpenNewAccountPage clickOpenNewAccount() {
        click(waitForElement(OPEN_NEW_ACCOUNT));
        return new OpenNewAccountPage(driver);
    }

    @Step("Navigate to Transfer Funds")
    public TransferFundsPage clickTransferFunds() {
        click(waitForElement(TRANSFER_FUNDS));
        return new TransferFundsPage(driver);
    }

    @Step("Click on account number link: {accountNumber}")
    public AccountActivityPage clickAccount(String accountNumber) {
        click(waitForElement(By.linkText(accountNumber)));
        return new AccountActivityPage(driver);
    }

    @Step("Log out")
    public LoginPage logout() {
        click(waitForElement(LOG_OUT));
        log.info("Clicked Log Out.");
        return new LoginPage(driver);
    }
}