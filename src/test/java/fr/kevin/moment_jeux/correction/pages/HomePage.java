package fr.kevin.moment_jeux.correction.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends AuthenticatedPage {

    protected HomePage(WebDriver driver) {
        super(driver);
    }

    // Ouvre la page d'accueil
    public void open(){
        goTo(BASE_URL);
    }

}
