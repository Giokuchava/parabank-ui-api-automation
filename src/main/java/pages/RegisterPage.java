package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the ParaBank Registration page.
 * URL: /parabank/register.htm
 */
public class RegisterPage extends BasePage {

    @FindBy(id = "customer.firstName")       private WebElement firstNameInput;
    @FindBy(id = "customer.lastName")        private WebElement lastNameInput;
    @FindBy(id = "customer.address.street")  private WebElement addressInput;
    @FindBy(id = "customer.address.city")    private WebElement cityInput;
    @FindBy(id = "customer.address.state")   private WebElement stateInput;
    @FindBy(id = "customer.address.zipCode") private WebElement zipCodeInput;
    @FindBy(id = "customer.phoneNumber")     private WebElement phoneInput;
    @FindBy(id = "customer.ssn")             private WebElement ssnInput;
    @FindBy(id = "customer.username")        private WebElement usernameInput;
    @FindBy(id = "customer.password")        private WebElement passwordInput;
    @FindBy(id = "repeatedPassword")         private WebElement confirmPasswordInput;

    @FindBy(xpath = "//input[@value='Register']")
    private WebElement registerButton;

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Navigate to Registration page")
    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register.htm");
        log.info("Opened registration page.");
        return this;
    }

    @Step("Fill in personal information")
    public RegisterPage fillPersonalInfo(String firstName, String lastName,
                                         String address, String city, String state,
                                         String zip, String phone, String ssn) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(addressInput, address);
        type(cityInput, city);
        type(stateInput, state);
        type(zipCodeInput, zip);
        type(phoneInput, phone);
        type(ssnInput, ssn);
        return this;
    }

    @Step("Fill in credentials: username={username}")
    public RegisterPage fillCredentials(String username, String password, String confirm) {
        type(usernameInput, username);
        type(passwordInput, password);
        type(confirmPasswordInput, confirm);
        log.info("Credentials set. Username: {}", username);
        return this;
    }

    @Step("Click Register button")
    public RegisterPage clickRegister() {
        click(registerButton);
        return this;
    }

    /**
     * Fast registration outcome check:
     * 1. If any error appears within 3s  → return false immediately (no 30s wait)
     * 2. If welcome header appears within 30s → return true
     * 3. Otherwise → return false
     *
     * This keeps negative tests fast (~3s) and positive tests reliable (~2s).
     */
    @Step("Verify registration success")
    public boolean isRegistrationSuccessful() {
        // Fast-fail: if an error is visible within 3 seconds, no need to wait longer
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//*[contains(@id,'errors') or contains(@class,'error')]")));
            log.info("Validation error detected — registration failed fast.");
            return false;
        } catch (Exception ignored) {
            // No error found within 3s — continue waiting for success
        }

        // Wait up to 30s for the welcome header (successful registration)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//h1[contains(text(),'Welcome')]")));
            log.info("Registration successful — Welcome header found.");
            return true;
        } catch (Exception e) {
            log.warn("Welcome header not found. URL: {}", driver.getCurrentUrl());
            return false;
        }
    }

    public String getWelcomeHeaderText() {
        try {
            return driver.findElement(By.xpath("//h1[contains(text(),'Welcome')]")).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Checks for ANY visible validation error instantly (no wait). */
    public boolean hasAnyValidationError() {
        return driver.findElements(By.xpath(
                        "//*[contains(@id,'errors') or contains(@class,'error')]"))
                .stream()
                .anyMatch(el -> {
                    try { return el.isDisplayed() && !el.getText().trim().isEmpty(); }
                    catch (Exception e) { return false; }
                });
    }

    /** Checks for password mismatch error instantly (no wait). */
    public boolean hasPasswordMismatchError() {
        return driver.findElements(By.xpath(
                        "//*[contains(@id,'repeatedPassword') or " +
                                "(contains(@id,'password') and contains(@id,'errors'))]"))
                .stream()
                .anyMatch(el -> {
                    try { return el.isDisplayed() && !el.getText().trim().isEmpty(); }
                    catch (Exception e) { return false; }
                });
    }

    public String getFirstNameError() { return getSpanError("customer.firstName.errors"); }
    public String getUsernameError()  { return getSpanError("customer.username.errors"); }
    public String getPasswordError()  { return getSpanError("customer.password.errors"); }

    private String getSpanError(String id) {
        return driver.findElements(By.id(id)).stream()
                .filter(el -> { try { return el.isDisplayed(); } catch (Exception e) { return false; } })
                .map(el -> el.getText().trim())
                .findFirst().orElse("");
    }
}