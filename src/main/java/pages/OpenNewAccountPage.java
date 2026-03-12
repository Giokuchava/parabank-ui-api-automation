package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object for the Open New Account page.
 * URL: /parabank/openaccount.htm
 */
public class OpenNewAccountPage extends BasePage {

    @FindBy(id = "type")
    private WebElement accountTypeSelect;

    @FindBy(id = "fromAccountId")
    private WebElement fromAccountSelect;

    @FindBy(xpath = "//input[@value='Open New Account']")
    private WebElement openAccountButton;

    @FindBy(xpath = "//h1[contains(text(),'Account Opened')]")
    private WebElement successHeader;

    @FindBy(id = "newAccountId")
    private WebElement newAccountId;

    @FindBy(xpath = "//p[contains(text(),'opened')]")
    private WebElement successMessage;

    public OpenNewAccountPage(WebDriver driver) {
        super(driver);
    }

    @Step("Select account type: {accountType}")
    public OpenNewAccountPage selectAccountType(String accountType) {
        // "CHECKING" or "SAVINGS"
        Select select = new Select(accountTypeSelect);
        select.selectByVisibleText(accountType);
        log.info("Selected account type: {}", accountType);
        return this;
    }

    @Step("Select from account (first option)")
    public OpenNewAccountPage selectFirstFromAccount() {
        Select select = new Select(fromAccountSelect);
        select.selectByIndex(0);
        return this;
    }

    @Step("Click Open New Account button")
    public OpenNewAccountPage clickOpenAccount() {
        click(openAccountButton);
        return this;
    }

    @Step("Verify account opened successfully")
    public boolean isAccountOpenedSuccessfully() {
        return isVisible(successHeader);
    }

    public String getNewAccountId() {
        return getText(newAccountId);
    }

    public String getSuccessMessage() {
        return getText(successMessage);
    }
}