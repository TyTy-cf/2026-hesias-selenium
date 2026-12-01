package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private final By username   = By.name("username");
    private final By password   = By.name("password");
    private final By submit     = By.cssSelector("button[type='submit']");
    private final By registerLink  = By.cssSelector("a[href='/inscription']");
    public LoginPage(WebDriver driver) { super(driver); }
    public LoginPage open() {
        goTo("/login");
        return this;
    }
    public HomePage loginAs(String login, String pwd) {
        type(username, login);
        type(password, pwd);
        click(submit);
        return new HomePage(driver);
    }

    public void loginWithEnter(String login, String pwd) {
        type(username, login);
        type(password, pwd);
        waitVisible(password).sendKeys(Keys.ENTER);
    }

    public boolean isUsernameDisplayed() {
        return waitVisible(username).isDisplayed();
    }

    public String getUsernamePlaceholder() {
        return waitVisible(username).getDomAttribute("placeholder");
    }

    public String getPasswordType() {
        return waitVisible(password).getDomAttribute("type");
    }

    public String getHeading() {
        return waitVisible(By.tagName("h1")).getText();
    }

    public boolean isRegisterLinkDisplayed() {
        return waitVisible(registerLink).isDisplayed();
    }

    public String waitForErrorUrl() {
        wait.until(ExpectedConditions.urlContains("error"));
        return getUrl();
    }

    public String getErrorMessage() {
        return waitVisible(By.className("invalid-feedback")).getText();
    }

    public String getSuccessMessage() {
        return waitVisible(By.cssSelector(".alert-success")).getText();
    }
}
