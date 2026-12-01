package tests;

import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.RegisterPage;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RegisterTest extends BaseTest {
    @Test // 3.7
    void testRegisterNewGamer() {
        String pseudo = "test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String email = pseudo + "@example.com";
        String password = "123";

        LoginPage login = new RegisterPage(driver).open()
                .register(pseudo, email, "01/01/2000", password);

        login.waitForUrl("/login");
        assertEquals("Votre compte a été créé avec succès !", login.getSuccessMessage());
        assertEquals(pseudo, login.loginAs(pseudo, password).getLoggedUserName());
    }
}
