package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the ParaBank Login section.
 * URL: /parabank/index.htm
 */
public class LoginPage extends BasePage {

    @FindBy(name = "username")
    private WebElement usernameInput;

    @FindBy(name = "password")
    private WebElement passwordInput;

    @FindBy(xpath = "//input[@value='Log In']")
    private WebElement loginButton;

    @FindBy(xpath = "//a[contains(text(),'Register')]")
    private WebElement registerLink;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Navigate to Login page")
    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/index.htm");
        log.info("Opened login page.");
        return this;
    }

    @Step("Login with username={username}")
    public AccountOverviewPage loginAs(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        log.info("Logged in as: {}", username);
        return new AccountOverviewPage(driver);
    }

    @Step("Attempt login with invalid credentials")
    public LoginPage loginWithInvalidCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        log.info("Attempted login with username: {}", username);
        return this;
    }

    /**
     * ParaBank renders the login error in different ways depending on version:
     *   <p class="error">The username and password could not be verified.</p>
     *   OR inside an <h1>Error!</h1> + <p> block
     * We try both and just check if any error text is present on the page.
     */
    @Step("Verify error message is displayed")
    public boolean isErrorMessageDisplayed() {
        // Try the most common ParaBank error locators
        String[] locators = {
                "//p[@class='error']",
                "//p[contains(@class,'error')]",
                "//span[@class='error']",
                "//div[@id='rightPanel']//p[contains(text(),'could not')]",
                "//div[@id='rightPanel']//p[contains(text(),'Error')]",
                "//b[contains(text(),'Error')]/..",
                "//p[contains(text(),'could not be verified')]",
                "//p[contains(text(),'username and password')]"
        };
        for (String xpath : locators) {
            try {
                WebElement el = driver.findElement(By.xpath(xpath));
                if (el.isDisplayed()) {
                    log.info("Error message found with locator: {}", xpath);
                    return true;
                }
            } catch (Exception ignored) {}
        }
        log.warn("No error message element found on page. Page source snippet: {}",
                driver.getPageSource().substring(
                        Math.max(0, driver.getPageSource().indexOf("rightPanel") - 50),
                        Math.min(driver.getPageSource().length(),
                                driver.getPageSource().indexOf("rightPanel") + 300)
                ));
        return false;
    }

    public String getErrorMessage() {
        String[] locators = {
                "//p[@class='error']",
                "//p[contains(@class,'error')]",
                "//div[@id='rightPanel']//p",
                "//p[contains(text(),'could not be verified')]"
        };
        for (String xpath : locators) {
            try {
                WebElement el = driver.findElement(By.xpath(xpath));
                if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                    return el.getText().trim();
                }
            } catch (Exception ignored) {}
        }
        return "";
    }

    @Step("Click Register link")
    public RegisterPage clickRegisterLink() {
        click(registerLink);
        return new RegisterPage(driver);
    }
}