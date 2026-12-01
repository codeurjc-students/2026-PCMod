package es.codeurjcstudents.pcmod.e2e.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@Tag("client-system")
public class AdminDashboardSystemTests {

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

  @Test
  public void AdminDashboardRenderTest() {

    login("admin@example.com", "adminpass");

    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("purchases-title")));
    String purchasesTitle = driver.findElement(By.id("purchases-title")).getText();
    assertThat(purchasesTitle).isEqualTo("Listado de compras:");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("order-1-title")));
    String orderTitle = driver.findElement(By.id("order-1-title")).getText();
    assertThat(orderTitle).contains("Pedido #");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("purchases-title")));
    String usersTitle = driver.findElement(By.id("users-title")).getText();
    assertThat(usersTitle).isEqualTo("Listado de usuarios:");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    String userTitle = driver.findElement(By.id("user-1-title")).getText();
    assertThat(userTitle).contains("Usuario #");

  }
  
}