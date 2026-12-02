import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GoogleSearchSeleniumTest {
    private static final String GOOGLE_URL = "https://www.google.com";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();

       // driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        driver.get(GOOGLE_URL);

        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @Test
    public void testSearch() {
        WebElement searchField = driver.findElement(By.name("q"));

        searchField.sendKeys("Selenide vs Selenium");
        searchField.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
        WebElement firstResult = driver.findElement(By.cssSelector("div.A6K0A[data-rpos=\"2\"] h3"));

        assertTrue(firstResult.isDisplayed());
        assertTrue(firstResult.getText().contains("Selenide"));
    }

    @Test
    public void testFeelingLuckyButton() {
        WebElement feelingLuckyButton =
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.FPdoLc input.RNmpXc")));

        assertTrue(feelingLuckyButton.isDisplayed());
        assertTrue(feelingLuckyButton.isEnabled());

        feelingLuckyButton.click();
        boolean isUrlChanged = wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(GOOGLE_URL)));
    }

    @Test
    public void testSettingsAndLanguageRefs() {
        WebElement settingsButton =
                driver.findElement(By.xpath("//div[contains(text(), 'Настройки') or contains(text(), 'Settings')]"));
       // WebElement languageRef = driver.findElement(By.xpath("//div[@id=\"SIvCob\"]//a"));

        assertTrue(settingsButton.isDisplayed());
//        assertTrue(languageRef.isDisplayed());
//        assertNotNull(languageRef.getAttribute("href"));

        //Кнопка настроек является div с выпадающим меню,
        // поэтому вместо самой кнопки производится нажатие и проверяется первый пункт 'Настроек поиска'
        //g-menu.EfFKwc g-menu-item:first-child a
        settingsButton.click();
        WebElement searchSettingsRef = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("g-menu.EfFKwc g-menu-item:first-child a")));

        assertTrue(searchSettingsRef.isDisplayed());
        assertNotNull(searchSettingsRef.getAttribute("href"));
    }

    @Test
    public void testBrandingElements() {
        WebElement logo = driver.findElement(By.cssSelector("svg.ESTs9d"));

        assertTrue(logo.isDisplayed());

        WebElement aboutRef = driver.findElement(By.cssSelector("div.osh6F a.eQtdDf:first-child"));

        assertTrue(aboutRef.isDisplayed());
        assertNotNull(aboutRef.getAttribute("href"));
        assertTrue(aboutRef.getAttribute("href").startsWith("https://about.google"));

        WebElement adRef = driver.findElement(By.cssSelector("div.osh6F a.eQtdDf:nth-child(2)"));

        assertTrue(adRef.isDisplayed());
        assertNotNull(adRef.getAttribute("href"));
        assertTrue(adRef.getAttribute("href").startsWith(GOOGLE_URL));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

}
