package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;

public class HomePage extends BasePage {
    private final By loggedUser = By.cssSelector("a.logged-user");
    private final By logoutButton = By.cssSelector("form[action='/logout'] button");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public String getLoggedUserName() {
        return waitVisible(loggedUser).getText();
    }

    public LoginPage logout() {
        click(logoutButton);
        return new LoginPage(driver);
    }
}
