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
public class CartSystemTests {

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

    prepareUserCart();
  }

  @AfterEach
  public void teardown() {
    if (driver != null) {
      driver.quit();
    }
  }

  private void prepareUserCart() {

    login("user@example.com", "userpass");
    driver.get("http://localhost:5173/cart");

    wait.until(ExpectedConditions.or(
        ExpectedConditions.presenceOfElementLocated(By.id("clear-cart-button")),
        ExpectedConditions.presenceOfElementLocated(By.id("empty-cart"))
    ));

    if (!driver.findElements(By.id("clear-cart-button")).isEmpty()) {
      scrollToAndClick(By.id("clear-cart-button"));
      wait.until(ExpectedConditions.presenceOfElementLocated(By.id("empty-cart")));
    }

    for (Long componentId : new Long[] { 10L, 11L }) {
      driver.get("http://localhost:5173/components/" + componentId);
      wait.until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart-button")));
      scrollToAndClick(By.id("add-to-cart-button"));
      wait.until(ExpectedConditions.textToBe(By.id("add-to-cart-button"), "Ya ha añadido este producto al carro de compra"));
    }
  }

  private void scrollToAndClick(By locator) {

    WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

    new Actions(driver)
        .scrollToElement(element)
        .perform();

    wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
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

  private Long getCartItemId(String componentName) {

    WebElement element = wait.until(
        ExpectedConditions.presenceOfElementLocated(
            By.xpath("//h3[starts-with(@id,'cartItem-name-') and normalize-space(.)='"
                + componentName + "']")
        )
    );

    String elementId = element.getAttribute("id");

    return Long.parseLong(elementId.replace("cartItem-name-", ""));
  }

  @Test
  public void cartWithProductsRenderTest() {

    driver.get("http://localhost:5173/cart");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cart-title")));
    String cartTitle = driver.findElement(By.id("cart-title")).getText();
    assertThat(cartTitle).isEqualTo("Resumen del carro de compra:");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cart-total")));
    String cartTotal = driver.findElement(By.id("cart-total")).getText();
    assertThat(cartTotal).isEqualTo("Total: 390.99 €");

    Long cartItemId = getCartItemId("Seagate BarraCuda 3.5");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-name-" + cartItemId)));
    String cartItemName = driver.findElement(By.id("cartItem-name-" + cartItemId)).getText();
    assertThat(cartItemName).isEqualTo("Seagate BarraCuda 3.5");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-brand-type-" + cartItemId)));
    String cartItemBrandType = driver.findElement(By.id("cartItem-brand-type-" + cartItemId)).getText();
    assertThat(cartItemBrandType).isEqualTo("Seagate | STORAGE");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-unit-price-" + cartItemId)));
    String cartItemUnitPrice = driver.findElement(By.id("cartItem-unit-price-" + cartItemId)).getText();
    assertThat(cartItemUnitPrice).isEqualTo("Precio unitario: 121.99 €/unidad");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-price-" + cartItemId)));
    String cartItemPrice = driver.findElement(By.id("cartItem-price-" + cartItemId)).getText();
    assertThat(cartItemPrice).isEqualTo("121.99 €");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("go-to-payment-button")));
    String finalButtonText = driver.findElement(By.id("go-to-payment-button")).getText();
    assertThat(finalButtonText).isEqualTo("Finalizar compra");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("clear-cart-button")));
    String clearButtonText = driver.findElement(By.id("clear-cart-button")).getText();
    assertThat(clearButtonText).isEqualTo("Vaciar carro de compra");

    assertThat(driver.findElements(By.id("empty-cart"))).isEmpty();
  }

  @Test
  public void cartWithoutProductsRenderTest() {

    login("admin@example.com", "adminpass");

    driver.get("http://localhost:5173/cart");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("empty-cart")));
    String emptyCart = driver.findElement(By.id("empty-cart")).getText();
    assertThat(emptyCart).isEqualTo("No ha añadido productos al carro de compra todavía.");

    assertThat(driver.findElements(By.id("go-to-payment-button"))).isEmpty();
    assertThat(driver.findElements(By.id("clear-cart-button"))).isEmpty();
  }

  @Test
  public void addToCartTest() {

    driver.get("http://localhost:5173/components/1");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("quantity-button-plus")));
    scrollToAndClick(By.id("quantity-button-plus"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("add-to-cart-button")));
    scrollToAndClick(By.id("add-to-cart-button"));

    wait.until(ExpectedConditions.textToBe(By.id("add-to-cart-button"), "Ya ha añadido este producto al carro de compra"));

    driver.get("http://localhost:5173/cart");

    Long cartItemId = getCartItemId("AMD Ryzen 7 7800X3D");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-name-" + cartItemId)));
    String cartItemName = driver.findElement(By.id("cartItem-name-" + cartItemId)).getText();
    assertThat(cartItemName).isEqualTo("AMD Ryzen 7 7800X3D");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-quantity-value-" + cartItemId)));
    String cartItemQuantity = driver.findElement(By.id("cartItem-quantity-value-" + cartItemId)).getText();
    assertThat(cartItemQuantity).isEqualTo("2");
  }

  @Test
  public void deleteFromCartTest() {

    driver.get("http://localhost:5173/cart");

    Long cartItemId = getCartItemId("Seagate BarraCuda 3.5");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("delete-from-cart-button-" + cartItemId)));

    scrollToAndClick(By.id("delete-from-cart-button-" + cartItemId));

    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cartItem-name-" + cartItemId)));

    assertThat(driver.getPageSource()).doesNotContain("Seagate BarraCuda 3.5");
  }

  @Test
  public void clearCartTest() {

    driver.get("http://localhost:5173/cart");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("clear-cart-button")));
    scrollToAndClick(By.id("clear-cart-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("empty-cart")));
    String emptyCart = driver.findElement(By.id("empty-cart")).getText();
    assertThat(emptyCart).isEqualTo("No ha añadido productos al carro de compra todavía.");
  }

  @Test
  public void updateCartTest() {

    driver.get("http://localhost:5173/components/1");

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("add-to-cart-button")));
    scrollToAndClick(By.id("add-to-cart-button"));

    wait.until(ExpectedConditions.textToBe(By.id("add-to-cart-button"), "Ya ha añadido este producto al carro de compra"));

    driver.get("http://localhost:5173/cart");

    Long cartItemId = getCartItemId("AMD Ryzen 7 7800X3D");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-name-" + cartItemId)));
    String cartItemName = driver.findElement(By.id("cartItem-name-" + cartItemId)).getText();
    assertThat(cartItemName).isEqualTo("AMD Ryzen 7 7800X3D");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-price-" + cartItemId)));
    String cartItemPrice = driver.findElement(By.id("cartItem-price-" + cartItemId)).getText();
    assertThat(cartItemPrice).isEqualTo("350.00 €");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-quantity-value-" + cartItemId)));
    String cartItemQuantity = driver.findElement(By.id("cartItem-quantity-value-" + cartItemId)).getText();
    assertThat(cartItemQuantity).isEqualTo("1");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("quantity-button-plus-" + cartItemId)));
    scrollToAndClick(By.id("quantity-button-plus-" + cartItemId));
    wait.until(ExpectedConditions.textToBe(By.id("cartItem-quantity-value-" + cartItemId), "2"));
    String updatedCartItemQuantity = driver.findElement(By.id("cartItem-quantity-value-" + cartItemId)).getText();
    assertThat(updatedCartItemQuantity).isEqualTo("2");
    wait.until(ExpectedConditions.textToBe(By.id("cartItem-price-" + cartItemId), "700.00 €"));

    String updatedCartItemPrice = driver.findElement(By.id("cartItem-price-" + cartItemId)).getText();
    assertThat(updatedCartItemPrice).isEqualTo("700.00 €");
  }

  @Test
  public void completePurchaseTest() {

    driver.get("http://localhost:5173/cart");

    Long cartItemId = getCartItemId("Seagate BarraCuda 3.5");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("delete-from-cart-button-" + cartItemId)));
    scrollToAndClick(By.id("delete-from-cart-button-" + cartItemId));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("go-to-payment-button")));
    scrollToAndClick(By.id("go-to-payment-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("empty-cart")));
    String emptyCart = driver.findElement(By.id("empty-cart")).getText();
    assertThat(emptyCart).isEqualTo("No ha añadido productos al carro de compra todavía.");

    driver.get("http://localhost:5173/me");
    
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("order-3-title")));
    String purchaseTitle = driver.findElement(By.id("order-3-title")).getText();
    assertThat(purchaseTitle).contains("Pedido #3-");
  }

  @Test
  public void completePurchaseWithInsufficientStockTest() {

    driver.get("http://localhost:5173/cart");

    Long cartItemId = getCartItemId("Seagate BarraCuda 3.5");
    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("quantity-button-plus-" + cartItemId)));
    scrollToAndClick(By.id("quantity-button-plus-" + cartItemId));
    wait.until(ExpectedConditions.textToBe(By.id("cartItem-quantity-value-" + cartItemId), "2"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("go-to-payment-button")));
    scrollToAndClick(By.id("go-to-payment-button"));

    wait.until(ExpectedConditions.presenceOfElementLocated(By.id("cartItem-name-" + cartItemId)));
    String cartItemName = driver.findElement(By.id("cartItem-name-" + cartItemId)).getText();
    assertThat(cartItemName).isEqualTo("Seagate BarraCuda 3.5");
    assertThat(driver.findElements(By.id("empty-cart"))).isEmpty();

  }

}
