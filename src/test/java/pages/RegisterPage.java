package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;

public class RegisterPage extends BasePage {
    private final By nickname = By.name("nickname");
    private final By email = By.name("email");
    private final By birthDate = By.name("birthedAt");
    private final By password = By.name("password");
    private final By submit = By.cssSelector("form.form-signin button[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        goTo("/inscription");
        return this;
    }

    public LoginPage register(String pseudo, String emailAddress, String date, String motDePasse) {
        type(nickname, pseudo);
        type(email, emailAddress);
        type(birthDate, date);
        type(password, motDePasse);
        click(submit);
        return new LoginPage(driver);
    }
}
