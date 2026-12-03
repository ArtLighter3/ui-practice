import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GoogleSearchSeleniumTest {
    private static final String GOOGLE_URL = "https://www.google.com";
    private static final String ABOUT_GOOGLE_URL = "https://about.google";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        //Нужно, чтобы не выдавалась капча при тестировании поиска
        options.addArguments("--disable-blink-features=AutomationControlled");

        driver = new ChromeDriver(options);

       // driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        driver.get(GOOGLE_URL);

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void search_loadsCorrectSearchResults() {
        //Ввод поиска
        WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("q")));

        searchField.sendKeys("Selenide vs Selenium");
        searchField.sendKeys(Keys.ENTER);

        //Проверка первого результата после загрузки
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search")));
        WebElement firstResult = driver.findElement(By.cssSelector("div.A6K0A[data-rpos=\"2\"] h3"));

        assertTrue(firstResult.isDisplayed());
        assertTrue(firstResult.getText().contains("Selenide"));
    }

    @Test
    public void feelingLuckyButton_isVisibleAndClickable_changesUrl() {
        //Проверка активности кнопки
        WebElement feelingLuckyButton =
                wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("div.FPdoLc input.RNmpXc")));

        assertTrue(feelingLuckyButton.isDisplayed());
        assertTrue(feelingLuckyButton.isEnabled());

        //Проверка нажатия кнопки
        feelingLuckyButton.click();

        boolean isUrlChanged = wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(GOOGLE_URL)));

        assertTrue(isUrlChanged);
    }

    @Test
    public void settingsAndTerms_areVisibleAndContaintRefs() {
        //Проверка отображения кнопок настроек и условий
        WebElement settingsButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(text(), 'Настройки') or contains(text(), 'Settings')]")
        ));
        WebElement termsRef = driver.findElement(By
                .xpath("//a[contains(@class, 'eQtdDf') and (contains(text(), 'Условия') or contains(text(), 'Terms'))]")
        );

        assertTrue(settingsButton.isDisplayed());
        assertTrue(termsRef.isDisplayed());
        assertNotNull(termsRef.getAttribute("href"));

        //Кнопка настроек является div с выпадающим меню,
        // поэтому вместо самой кнопки производится нажатие и проверяется первый пункт 'Настроек поиска'
        settingsButton.click();
        WebElement searchSettingsRef = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("g-menu.EfFKwc g-menu-item:first-child a"))
        );

        assertTrue(searchSettingsRef.isDisplayed());
        assertNotNull(searchSettingsRef.getAttribute("href"));
    }

    @Test
    public void brandingElements_areVisibleAndContainCorrectRefs() {
        //Проверка логотипа
        WebElement logo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("svg.ESTs9d")));

        assertTrue(logo.isDisplayed());

        //Проверка 'О нас'
        WebElement aboutRef = driver.findElement(By.cssSelector("div.osh6F a.eQtdDf:first-child"));

        assertTrue(aboutRef.isDisplayed());
        assertNotNull(aboutRef.getAttribute("href"));
        assertTrue(aboutRef.getAttribute("href").startsWith(ABOUT_GOOGLE_URL));

        //Проверка 'Реклама'
        WebElement adRef = driver.findElement( By.cssSelector("div.osh6F a.eQtdDf:nth-child(2)"));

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
