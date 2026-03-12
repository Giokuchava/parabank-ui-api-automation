package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the Account Activity (transaction list) page.
 * Includes explicit waits for dynamically loaded account data fields.
 */
public class AccountActivityPage extends BasePage {

    @FindBy(id = "accountId")
    private WebElement accountIdText;

    @FindBy(id = "balance")
    private WebElement balanceText;

    @FindBy(id = "availableBalance")
    private WebElement availableBalanceText;

    @FindBy(xpath = "//table[@id='transactionTable']//tr[not(@class='header')]//td[2]")
    private List<WebElement> transactionDescriptions;

    public AccountActivityPage(WebDriver driver) {
        super(driver);
    }

    @Step("Get account ID from activity page")
    public String getAccountId() {
        // Wait until the accountId element is non-empty (page loads data async)
        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBe(By.id("accountId"), "")
        ));
        return getText(accountIdText);
    }

    @Step("Get account balance")
    public String getBalance() {
        // Wait until balance is populated
        wait.until(driver -> {
            String text = balanceText.getText().trim();
            return !text.isEmpty();
        });
        return getText(balanceText);
    }

    @Step("Get available balance")
    public String getAvailableBalance() {
        wait.until(driver -> {
            String text = availableBalanceText.getText().trim();
            return !text.isEmpty();
        });
        return getText(availableBalanceText);
    }

    @Step("Get transaction count")
    public int getTransactionCount() {
        return transactionDescriptions.size();
    }

    public List<String> getTransactionDescriptions() {
        return transactionDescriptions.stream()
                .map(this::getText)
                .collect(Collectors.toList());
    }
}