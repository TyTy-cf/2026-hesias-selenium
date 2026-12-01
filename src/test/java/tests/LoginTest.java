package tests;

import org.junit.jupiter.api.Test;
import pages.GamePage;
import pages.HomePage;
import pages.LoginPage;
import pages.RegisterPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginTest extends BaseTest {
    @Test
    void adminCanLogIn() {
        String user = new LoginPage(driver).open().loginAs("admin", "123")
                .getLoggedUserName();
        assertEquals("admin", user);
    }

    @Test // 1.2
    void testLoginPageIsDisplayed() {
        LoginPage login = new LoginPage(driver).open();
        assertTrue(login.isUsernameDisplayed());
        assertEquals("Se connecter", login.GetTitle());
    }

    @Test // 1.3
    void testGamesPageRedirectsToLogin() {
        String url = new GamePage(driver)
                .open()
                .waitForUrl("/login");
        assertTrue(url.endsWith("/login"));
    }

    @Test // 1.4
    void testNavigateBackToLogin() {
        LoginPage login = new LoginPage(driver).open();
        RegisterPage register = new RegisterPage(driver).open();
        register.back();
        assertTrue(login.waitForUrl("/login").endsWith("/login"));
        login.forward();
        assertTrue(register.waitForUrl("/inscription").endsWith("/inscription"));
    }

    @Test // 2.1
    void testLoginFormElements() {
        LoginPage login = new LoginPage(driver).open();
        assertTrue(login.isUsernameDisplayed());
        assertEquals("Pseudo ou email", login.getUsernamePlaceholder());
        assertEquals("password", login.getPasswordType());
        assertTrue(login.getHeading().contains("Se connecter"));
        assertTrue(login.isRegisterLinkDisplayed());
    }

    @Test // 3.2
    void testLoginAsGamer() {
        HomePage home = new LoginPage(driver).open().loginAs("jacklynhyde", "123");
        assertEquals("jacklynhyde", home.getLoggedUserName());
        assertEquals("Avis", home.GetTitle());
    }

    @Test // 3.3
    void testLoginWithEmail() {
        new LoginPage(driver).open().loginWithEnter("admin@gmail.com", "123");
        assertEquals("admin", new HomePage(driver).getLoggedUserName());
    }

    @Test // 3.4
    void testLoginWithWrongPassword() {
        LoginPage login = new LoginPage(driver).open();
        login.loginWithEnter("admin@gmail.com", "xxx");
        assertTrue(login.waitForErrorUrl().contains("error"));
        assertEquals("Identifiants sont incorrects !", login.getErrorMessage());
    }

    @Test // 3.6
    void testLogout() {
        HomePage home = new LoginPage(driver).open().loginAs("admin", "123");
        assertEquals("admin", home.getLoggedUserName());
        LoginPage login = home.logout();
        assertTrue(login.waitForUrl("/login").endsWith("/login"));
        assertTrue(new GamePage(driver).open().waitForUrl("/login").endsWith("/login"));
    }
}
