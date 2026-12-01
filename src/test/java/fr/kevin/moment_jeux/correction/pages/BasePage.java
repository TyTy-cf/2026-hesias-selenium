package fr.kevin.moment_jeux.correction.pages;

import fr.kevin.moment_jeux.correction.utils.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected static final String BASE_URL = "http://localhost:" + TestConfig.get("server.port");
    protected static final String LOGIN_URL = BASE_URL + "/login";
    protected static final String GAME_URL = BASE_URL + "/jeu";
    protected static final String REGISTER_URL = BASE_URL + "/inscription";
    private final By flashMessage = By.cssSelector(".alert");

    protected WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void goTo(String path) {
        driver.get(path);
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void keyEnter(By locator) {
        waitClickable(locator).sendKeys(Keys.ENTER);
    }

    protected void type(By locator, String text) {
        WebElement field = waitVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    public String getText(By locator) {
        return waitVisible(locator).getText();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public boolean isExpectedUrl(String url) {
        return wait.until(ExpectedConditions.urlContains(url));
    }

    public void back() {
        driver.navigate().back();
    }

    public void forward() {
        driver.navigate().forward();
    }

    // Renvoie le texte du message affiché en haut de page
    public String getFlashMessage(){
        return waitVisible(flashMessage).getText();
    }

    // Attend que le message disparaisse
    public boolean isFlashMessageGone(){
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(flashMessage)
        );
    }

    // 	Attend la pop-up JavaScript et renvoie son texte
    public String getAlertText(){
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    // Clique sur "OK" dans la pop-up
    public void acceptAlert(){
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    // Clique sur "Annuler" dans la pop-up
    public void dismissAlert(){
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
    }

}
