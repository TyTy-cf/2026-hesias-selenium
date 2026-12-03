package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.BasePage;
import fr.kevin.moment_jeux.correction.utils.TestConfig;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@ActiveProfiles("test")
public abstract class BaseTest {

    private static final String BROWSER = TestConfig.get("browser", "chrome").toLowerCase();
    private static final String GRID_URL = TestConfig.get("grid.url", "");
    private static final boolean HEADLESS = "true".equalsIgnoreCase(TestConfig.get("headless", "false"));
    protected WebDriver driver;
    private static final AtomicBoolean environmentWritten = new AtomicBoolean(false);

    @RegisterExtension
    AfterTestExecutionCallback screenshotOnFailure = context -> {
        if (context.getExecutionException().isPresent() && driver != null) {
            Allure.addAttachment("Capture d'écran", "image/png",
                    new ByteArrayInputStream(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)), "png");
        }
    };

    @BeforeEach
    public void setUp() throws MalformedURLException {
        AbstractDriverOptions<?> options = "firefox".equals(BROWSER) ? firefoxOptions() : chromeOptions();

        if (GRID_URL.isBlank()) {
            driver = options instanceof FirefoxOptions firefox ? new FirefoxDriver(firefox) : new ChromeDriver((ChromeOptions) options);
        } else {
            RemoteWebDriver remote = new RemoteWebDriver(URI.create(GRID_URL).toURL(), options);
            remote.setFileDetector(new LocalFileDetector());
            driver = remote;
        }
        writeAllureEnvironment();
    }

    private ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", Map.of(
                "profile.password_manager_leak_detection", false
        ));
        options.addArguments("--lang=fr-FR", "--window-size=1920,1080");
        options.addArguments("--force-prefers-reduced-motion");
        if (HEADLESS) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference("intl.accept_languages", "fr-FR, fr");
        options.addArguments("--width=1920", "--height=1080");
        if (HEADLESS) {
            options.addArguments("-headless");
        }
        return options;
    }

    private void writeAllureEnvironment() {
        if (!environmentWritten.compareAndSet(false, true)) {
            return;
        }
        Capabilities capabilities = ((HasCapabilities) driver).getCapabilities();
        String content = String.join("\n",
                "Navigateur=" + capabilities.getBrowserName() + " " + capabilities.getBrowserVersion(),
                "Grid=" + (GRID_URL.isBlank() ? "non (navigateur local)" : GRID_URL),
                "Application=" + BasePage.BASE_URL,
                "");
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        try {
            Files.createDirectories(results);
            Files.writeString(results.resolve("environment.properties"), content);
        } catch (IOException e) {
            throw new UncheckedIOException("Écriture impossible de environment.properties", e);
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

}
