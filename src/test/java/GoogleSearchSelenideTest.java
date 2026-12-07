import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;

import static com.codeborne.selenide.WebDriverConditions.url;

import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.*;

public class GoogleSearchSelenideTest {
    private static final String GOOGLE_URL = "https://www.google.com";
    private static final String ABOUT_GOOGLE_URL = "https://about.google";

    @BeforeAll
    public static void setUp() {
        //Нужно, чтобы не выдавалась капча при тестировании поиск
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        Configuration.browserCapabilities = options;
    }

    @BeforeEach
    public void openGoogle() {
        open(GOOGLE_URL);
    }

    @Test
    public void search_loadsCorrectSearchResults() {
        //Ввод поиска
        $(byName("q")).setValue("Selenide vs Selenium").pressEnter();

        //Проверка первого результата после загрузки
        $("div.A6K0A[data-rpos='2'] h3")
                .shouldBe(visible)
                .shouldHave(text("Selenide"));
    }

    @Test
    public void feelingLuckyButton_isVisibleAndClickable_changesUrl() {
        //Проверка активности кнопки
        $("div.FPdoLc").$("input.RNmpXc").shouldBe(visible, enabled)

        //Проверка нажатия кнопки
                .click();
        webdriver().shouldNotHave(url(GOOGLE_URL));
    }

    @Test
    public void settingsAndTerms_areVisibleAndContainRefs() {
        //Проверка ссылки настроек поиска в выпадающем меню настроек
        $(byText("Настройки")).shouldBe(visible).click();
        $("g-menu.EfFKwc g-menu-item:first-child a").shouldBe(visible).shouldHave(attribute("href"));

        //Проверка ссылки 'Условия'
        $(byText("Условия")).shouldBe(visible).shouldHave(attribute("href"));
    }

    @Test
    public void brandingElements_areVisibleAndContainCorrectRefs() {
        //Проверка логотипа
        $("svg.ESTs9d").shouldBe(visible);

        //Проверка 'О нас'
        $$("div.osh6F a.eQtdDf").get(0)
                .shouldBe(visible)
                .shouldHave(attributeMatching("href", String.format("^%s.*", ABOUT_GOOGLE_URL)));

        //Проверка 'Реклама'
        $$("div.osh6F a.eQtdDf").get(1)
                .shouldBe(visible)
                .shouldHave(attributeMatching("href", String.format("^%s.*", GOOGLE_URL)));
    }

}
