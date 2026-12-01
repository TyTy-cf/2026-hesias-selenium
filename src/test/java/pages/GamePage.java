package pages;

import org.openqa.selenium.WebDriver;

public class GamePage extends BasePage {
    public GamePage(WebDriver driver) {
        super(driver);
    }

    public GamePage open() {
        goTo("/jeu");
        return this;
    }

}
