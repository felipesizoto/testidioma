package steps;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Quando;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.E;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.Assert.assertEquals;

public class LanguageSteps {

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setUp() {
        this.driver = runner.TestRunner.driver;
        this.wait = new WebDriverWait(this.driver, java.time.Duration.ofSeconds(15));
    }

    @After
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }

    private WebElement findClickable(By... locators) {
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (Exception ignored) {
            }
        }
        throw new org.openqa.selenium.TimeoutException("No clickable locator matched");
    }

    private WebElement findClickableWithTimeout(long seconds, By... locators) {
        WebDriverWait shortWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(seconds));
        for (By locator : locators) {
            try {
                return shortWait.until(ExpectedConditions.elementToBeClickable(locator));
            } catch (Exception ignored) {
            }
        }
        throw new org.openqa.selenium.TimeoutException("No clickable locator matched within " + seconds + "s");
    }

    private WebElement findVisible(By... locators) {
        for (By locator : locators) {
            try {
                return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (Exception ignored) {
            }
        }
        throw new org.openqa.selenium.TimeoutException("No visible locator matched");
    }


    @Dado("que acesso o site da plataforma")
    public void acessoSite() {
        driver.get("https://iterasys.com/");
    }

    @E("que estou logado com email {string} e senha {string}")
    public void login(String email, String senha) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("user-menu-toggle"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(senha);
        driver.findElement(By.id("loginbtn")).click();
    }

    @Quando("abro o menu do usuário")
    public void abreMenuUsuario() {
        try {
            WebElement btn = findClickable(
                    By.id("user-menu-toggle"),
                    By.xpath("//a[contains(@class,'dropdown-toggle') or contains(@aria-label,'user')]")
            );
            btn.click();
        } catch (org.openqa.selenium.TimeoutException e) {
            throw e;
        }
    }

    @E("altero o idioma para English")
    public void alteraIdioma() {
        try {
            WebElement idiomaMenu = findClickable(
                    By.xpath("//a[contains(.,'Idioma') or contains(.,'Language') or contains(@title,'Idioma')]")
            );
            idiomaMenu.click();

            // utiliza espera menor para o link English, evita esperar demais
                // localizar o link English com a espera padrão (mais robusta)
            WebElement english = findClickableWithTimeout(3,
                    By.xpath("//a[normalize-space(.)='English']"),
                    By.linkText("English"),
                    By.partialLinkText("English")
            );
            english.click();
            // breve pausa para que a alteração de texto fique visível
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        } catch (org.openqa.selenium.TimeoutException e) {
            throw e;
        }
    }

    @Entao("valido que a Timeline mudou para English")
    public void validaTimeline() {
        WebElement timeline = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("instance-2643-header")
        ));
        assertEquals("Timeline", timeline.getText());
    }

    @E("valido que o filtro Categorias mudou para English")
    public void validaFiltroCategorias() {
        WebElement categorias = findVisible(
                By.xpath("//*[normalize-space(text())='Categories']"),
                By.xpath("//*[normalize-space(text())='Categorias']"),
                By.id("drop-down-69a2060e208cd"),
                By.cssSelector("[id^='drop-down']")
        );
        String atual = categorias.getText().trim();
        assertEquals("BUG: filtro ainda aparece em Português após mudar para English. Encontrado: '" + atual + "'", "Categories", atual);
    }

    @E("fecho o navegador")
    public void fechaNavegador() {
        // driver.quit() agora realizado automaticamente no @After
    }
}