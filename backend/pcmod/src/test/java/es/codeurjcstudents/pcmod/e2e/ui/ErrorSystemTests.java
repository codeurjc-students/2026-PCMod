package es.codeurjcstudents.pcmod.e2e.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@Tag("client-system")
public class ErrorSystemTests {

  private WebDriver driver;
  private WebDriverWait wait;

  @BeforeEach
  public void setupTest() {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--incognito");
    options.addArguments("--disable-notifications");
    options.addArguments("--disable-features=PasswordLeakDetection");
    options.addArguments("--headless");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    options.addArguments("--window-size=1920,1080");

    driver = new ChromeDriver(options);
    wait = new WebDriverWait(driver, Duration.ofSeconds(10));
  }

  @AfterEach
  public void teardown() {
    if (driver != null) {
      driver.quit();
    }
  }

  private void scrollToAndClick(By locator) {

    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

    new Actions(driver)
        .scrollToElement(element)
        .perform();

    wait.until(ExpectedConditions.elementToBeClickable(element)).click();

  }

  private void login(String email, String pass) {

    driver.get("http://localhost:5173/login");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("password")));

    driver.findElement(By.id("email")).sendKeys(email);
    driver.findElement(By.id("password")).sendKeys(pass);

    scrollToAndClick(By.name("login-button"));

    wait.until(ExpectedConditions.urlToBe("http://localhost:5173/"));

  }

  private void checkError(int status, String expectedMessage) {

    WebElement errorContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("error-container")));
    WebElement errorTitle = errorContainer.findElement(By.className("error-code"));
    WebElement errorMessage = errorContainer.findElement(By.className("error-message"));

    assertThat(errorTitle.getText()).isEqualTo("Error " + status);
    assertThat(errorMessage.getText()).isEqualTo(expectedMessage);
    assertThat(errorContainer.findElement(By.tagName("button")).getText()).isEqualTo("Volver a la página anterior");

  }

  @Test
  public void checkError400Test() {

    driver.get("http://localhost:5173/components/badId");
    checkError(400, "Ha fallado la petición. Por favor, revise los datos introducidos.");

  }

  @Test
  public void checkError404Test() {

    driver.get("http://localhost:5173/components/99");

    checkError(404, "No se ha encontrado la página que está buscando.");

  }

  @Test
  public void checkError401Test() {

    driver.get("http://localhost:5173/components/create");

    checkError(401, "Debe iniciar sesión para ver esta página.");

  }

  @Test
  public void checkError403Test() {

    login("user@example.com", "userpass");

    driver.get("http://localhost:5173/components/create");

    checkError(403, "No tiene permiso para ver esta página.");

  }

}
