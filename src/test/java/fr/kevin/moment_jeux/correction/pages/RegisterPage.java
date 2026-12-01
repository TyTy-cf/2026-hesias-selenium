package fr.kevin.moment_jeux.correction.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private final By nickname = By.name("nickname");
    private final By email = By.name("email");
    private final By birthedAt = By.name("birthedAt");
    private final By password = By.name("password");
    private final By submit = By.cssSelector("button[type='submit']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        goTo(REGISTER_URL);
        return this;
    }

    public LoginPage registerAs(String login, String pwd, String birthedAt, String email) {
        type(nickname, login);
        type(password, pwd);
        type(this.birthedAt, birthedAt);
        type(this.email, email);
        click(submit);
        return new LoginPage(driver);
    }

    // Remplit les quatre champs
    public RegisterPage fillForm(String nickname, String email, String birthDate, String password){
        type(this.nickname, nickname);
        type(this.email, email);
        type(this.birthedAt, birthDate);
        type(this.password, password);
        return this;
    }

    // Envoie un formulaire valide
    public LoginPage submit(){
        click(submit);
        return new LoginPage(driver);
    }

    // Envoie un formulaire invalide
    public RegisterPage submitExpectingErrors(){
        return fillForm("test", "test", "10102000", "test");
    }

}
