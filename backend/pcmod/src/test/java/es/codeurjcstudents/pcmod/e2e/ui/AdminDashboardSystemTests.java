package es.codeurjcstudents.pcmod.e2e.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

  private void registerUser(String name, String surname, String username, String address, String email, String password) {
    driver.get("http://localhost:5173/register");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
    driver.findElement(By.id("name")).sendKeys(name);
    driver.findElement(By.id("surname")).sendKeys(surname);
    driver.findElement(By.id("username")).sendKeys(username);
    driver.findElement(By.id("address")).sendKeys(address);
    driver.findElement(By.id("email")).sendKeys(email);
    driver.findElement(By.id("password")).sendKeys(password);

    scrollToAndClick(By.name("save-user-button"));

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
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    assertThat(driver.findElement(By.id("user-1-update-button")).isDisplayed()).isTrue();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-delete-button")));
    assertThat(driver.findElement(By.id("user-1-delete-button")).isDisplayed()).isTrue();

  }

  @Test
  public void deleteUserTest() {
    registerUser("delete_name", "delete_surname", "delete_username", "c/delete_test 1", "usertodelete@example.com", "Delete_Pass1");

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    WebElement userCard = wait.until(browser -> browser.findElements(By.cssSelector(".user-card")).stream()
      .filter(card -> card.getText().contains("delete_username"))
      .findFirst()
      .orElse(null));
    WebElement deleteButton = userCard.findElement(By.cssSelector("button[id$='-delete-button']"));
    scrollToAndClick(By.id(deleteButton.getAttribute("id")));

    WebElement deleteModal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    assertThat(deleteModal.findElement(By.className("modal-title")).getText())
        .isEqualTo("¿Está seguro de que desea borrar la cuenta de @delete_username?");

    scrollToAndClick(By.cssSelector(".modal-footer .pcmod-danger-button"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    wait.until(browser -> browser.findElements(By.cssSelector(".user-card")).stream()
      .noneMatch(card -> card.getText().contains("delete_username")));
  }

  @Test
  public void cancelUserAccountDeletionTest() {
    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-delete-button")));
    scrollToAndClick(By.id("user-1-delete-button"));

    WebElement deleteModal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    assertThat(deleteModal.findElement(By.className("modal-title")).getText())
      .isEqualTo("¿Está seguro de que desea borrar la cuenta de @user_example?");
    assertThat(deleteModal.findElement(By.className("modal-body")).getText())
      .contains("Todos sus datos se perderán y no podrá recuperarlos.")
      .contains("Esta acción no se puede deshacer.");

    scrollToAndClick(By.cssSelector(".modal-footer .btn-secondary"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    assertThat(driver.findElement(By.id("user-1-title")).getText()).contains("Usuario #1");
  }

  @Test
  public void closeUserAccountDeletionModalWithCloseButtonTest() {
    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-delete-button")));
    scrollToAndClick(By.id("user-1-delete-button"));

    WebElement deleteModal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    assertThat(deleteModal.findElement(By.className("modal-title")).getText())
        .isEqualTo("¿Está seguro de que desea borrar la cuenta de @user_example?");
    assertThat(deleteModal.findElement(By.className("modal-body")).getText())
        .contains("Todos sus datos se perderán y no podrá recuperarlos.")
        .contains("Esta acción no se puede deshacer.");

    scrollToAndClick(By.cssSelector(".modal-header .btn-close"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    assertThat(driver.findElement(By.id("user-1-title")).getText()).contains("Usuario #1");
  }

  @Test
  public void updatesUserWithValidCredentialsAsAdminTest() throws Exception {

    registerUser("updateAsAdmin_name", "updateAsAdmin_surname", "updateAsAdmin_username", "c/updateAsAdmin_test 1", "userUpdateAsAdmin@example.com", "UpdateAsAdmin_Pass1");

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    WebElement userCard = wait.until(browser -> browser.findElements(By.cssSelector(".user-card")).stream()
        .filter(card -> card.getText().contains("updateAsAdmin_username"))
        .findFirst()
        .orElse(null));
    assertThat(userCard).isNotNull();

    WebElement updateButton = userCard.findElement(By.cssSelector("button[id$='-update-button']"));
    scrollToAndClick(By.id(updateButton.getAttribute("id")));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
    driver.findElement(By.id("name")).clear();
    driver.findElement(By.id("name")).sendKeys("updatedAsAdmin_name");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("surname")));
    driver.findElement(By.id("surname")).clear();
    driver.findElement(By.id("surname")).sendKeys("updatedAsAdmin_surname");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
    driver.findElement(By.id("username")).clear();
    driver.findElement(By.id("username")).sendKeys("updatedAsAdmin_username");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("address")));
    driver.findElement(By.id("address")).clear();
    driver.findElement(By.id("address")).sendKeys("c/updatedAsAdmin_test 1");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
    driver.findElement(By.id("email")).clear();
    driver.findElement(By.id("email")).sendKeys("userUpdatedAsAdmin@example.com");

    String imagePath = Files.createTempFile("valid-image", ".png").toString();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("image")));
    driver.findElement(By.id("image")).sendKeys(imagePath);

    scrollToAndClick(By.name("save-user-button"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));

    WebElement updatedCard = wait.until(browser -> browser.findElements(By.cssSelector(".user-card")).stream()
        .filter(card -> card.getText().contains("updatedAsAdmin_username"))
        .findFirst()
        .orElse(null));
    assertThat(updatedCard).isNotNull();
    assertThat(updatedCard.getText())
        .contains("updatedAsAdmin_name")
        .contains("updatedAsAdmin_surname")
        .contains("updatedAsAdmin_username")
        .contains("c/updatedAsAdmin_test 1")
        .contains("userUpdatedAsAdmin@example.com");

    Files.deleteIfExists(Paths.get(imagePath));

  }

  @Test
  public void updatesWithVoidCredentialsAsAdminTest() {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name")));
    driver.findElement(By.id("name")).clear();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("surname")));
    driver.findElement(By.id("surname")).clear();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
    driver.findElement(By.id("username")).clear();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("address")));
    driver.findElement(By.id("address")).clear();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
    driver.findElement(By.id("email")).clear();

    scrollToAndClick(By.name("save-user-button"));

    WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    assertThat(modal.getText())
        .contains("Por favor, ingrese un nombre válido.")
        .contains("Por favor, ingrese un apellido válido.")
        .contains("Por favor, ingrese un nombre de usuario válido.")
        .contains("Por favor, ingrese una dirección válida.")
        .contains("Por favor, ingrese un correo electrónico válido.");

  }

  @Test
  public void updatesWithExistingCredentialsTest() {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
    driver.findElement(By.id("username")).clear();
    driver.findElement(By.id("username")).sendKeys("admin_example");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
    driver.findElement(By.id("email")).clear();
    driver.findElement(By.id("email")).sendKeys("admin@example.com");

    scrollToAndClick(By.name("save-user-button"));

    WebElement errorMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("error-message")));
    assertThat(errorMessage.getText())
        .contains("El nombre de usuario ya existe.")
        .contains("El email ya existe.");

  }

  @Test
  public void updatesWithInvalidFormatCredentialsTest() {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
    driver.findElement(By.id("email")).clear();
    driver.findElement(By.id("email")).sendKeys("sample@example");

    scrollToAndClick(By.name("save-user-button"));

    WebElement errorMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("error-message")));
    assertThat(errorMessage.getText()).contains("El formato del email no es válido");

  }

  @Test
  public void updatesWithInvalidImageFormatTest() throws Exception {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    Path tempFile = Files.createTempFile("user", ".txt");
    Files.writeString(tempFile, "dummy image");
    String imagePath = tempFile.toAbsolutePath().toString();
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("image")));
    driver.findElement(By.id("image")).sendKeys(imagePath);

    scrollToAndClick(By.name("save-user-button"));

    WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    assertThat(modal.getText()).contains("Hubo un error al subir la imagen.");

    Files.deleteIfExists(Paths.get(imagePath));

  }

  @Test
  public void cancelUserAccountUpdateTest() {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    scrollToAndClick(By.id("cancel-user-button"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    assertThat(driver.findElement(By.id("user-1-title")).getText()).contains("Usuario #1");

  }

  @Test
  public void closesUserAccountUpdateModalWithCloseButtonTest() {

    login("admin@example.com", "adminpass");
    driver.get("http://localhost:5173/admin");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-update-button")));
    scrollToAndClick(By.id("user-1-update-button"));

    wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal.show")));
    scrollToAndClick(By.cssSelector(".modal-header .btn-close"));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-1-title")));
    assertThat(driver.findElement(By.id("user-1-title")).getText()).contains("Usuario #1");

  }
}