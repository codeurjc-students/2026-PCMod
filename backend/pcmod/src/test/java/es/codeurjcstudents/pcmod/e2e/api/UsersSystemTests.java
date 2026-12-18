package es.codeurjcstudents.pcmod.e2e.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.io.InputStream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import es.codeurjcstudents.pcmod.service.EmailService;

@Tag("server-system")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class UsersSystemTests {

  @LocalServerPort
  private int port;

  @MockitoBean
  private EmailService emailService;

  @BeforeEach
  public void setup() {
    RestAssured.port = port;
    RestAssured.baseURI = "https://localhost";
    RestAssured.basePath = "/api/v1/";
    RestAssured.useRelaxedHTTPSValidation();
  }

  @Test
  public void login() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("error", nullValue())
        .body("message", equalTo("Auth successful. Tokens are created in cookie."))
        .body("status", equalTo("SUCCESS"))
        .cookie("AuthToken", notNullValue())
        .cookie("RefreshToken", notNullValue());
  }

  @Test
  public void loginError() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "pass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"))
        .body("status", equalTo(401))
        .body("message", equalTo("Inicie sesión para continuar."));
  }

  @Test
  public void refresh() {
    String refreshToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "username": "user@example.com",
              "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200)
        .extract().cookie("RefreshToken");

    given()
        .cookie("RefreshToken", refreshToken)
        .when().post("auth/refresh")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("error", nullValue())
        .body("message", equalTo("Auth successful. Tokens are created in cookie."))
        .body("status", equalTo("SUCCESS"));
  }

  @Test
  public void logout() {
    given().header("Content-Type", "application/json")
        .when().post("auth/logout")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("error", nullValue())
        .body("message", equalTo("Logout successfully"))
        .body("status", equalTo("SUCCESS"))
        .cookie("AuthToken", emptyString())
        .cookie("RefreshToken", emptyString());
  }

  @Test
  public void getMeWithoutBeingLoggedIn() {
    given()
        .header("Content-Type", "application/json")
        .when().get("users/me")
        .then().statusCode(401).contentType(ContentType.JSON);
  }

  @Test
  public void getLoggedMe() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("error", nullValue())
        .body("message", equalTo("Auth successful. Tokens are created in cookie."))
        .body("status", equalTo("SUCCESS"))
        .cookie("AuthToken", notNullValue())
        .cookie("RefreshToken", notNullValue())
        .extract().cookie("AuthToken");

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().get("users/me")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("id", equalTo(1))
        .body("name", equalTo("user"))
        .body("surname", equalTo("example"))
        .body("username", equalTo("user_example"))
        .body("email", equalTo("user@example.com"))
        .body("address", equalTo("c/example_address 1"))
        .body("roles[0]", equalTo("REGISTERED_USER"));
  }

  @Test
  public void getPublicUser() {
    given()
        .header("Content-Type", "application/json")
        .when().get("users/1/public")
        .then().statusCode(200).contentType(ContentType.JSON)
        .body("id", equalTo(1))
        .body("username", equalTo("user_example"));
  }

  @Test
  public void getNonExistingPublicUser() {
    given()
        .header("Content-Type", "application/json")
        .when().get("users/99/public")
        .then().statusCode(404).contentType(ContentType.JSON)
        .body("error", equalTo("Not Found"))
        .body("message", equalTo("Usuario no encontrado."));
  }

  @Test
  public void getAllUsersAsNoLoggedIn() {
    given().header("Content-Type", "application/json")
      .when().get("users/all")
      .then().statusCode(401).contentType(ContentType.JSON)
      .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void getAllUsersAsLoggedIn() {

    String authToken = given()
    .header("Content-Type", "application/json")
    .body("""
        {
            "username": "user@example.com",
            "password": "userpass"
        }
        """)
    .when().post("auth/login")
    .then().statusCode(200).contentType(ContentType.JSON)
    .extract().cookie("AuthToken");
    
    given()
      .cookie("AuthToken", authToken)
      .header("Content-Type", "application/json")
      .when().get("users/all")
      .then().statusCode(403).contentType(ContentType.JSON)
      .body("error", equalTo("Forbidden"));
  }

  @Test
  public void getAllUsersAsAdmin() {

    String authToken = given()
    .header("Content-Type", "application/json")
    .body("""
        {
            "username": "admin@example.com",
            "password": "adminpass"
        }
        """)
    .when().post("auth/login")
    .then().statusCode(200).contentType(ContentType.JSON)
    .extract().cookie("AuthToken");
    
    given()
      .cookie("AuthToken", authToken)
      .header("Content-Type", "application/json")
      .when().get("users/all")
      .then().statusCode(200).contentType(ContentType.JSON)
      .body("content", hasSize(2))
      .body("numberOfElements", equalTo(2))
      .body("totalPages", equalTo(1))
      .body("pageable.pageNumber", equalTo(0));
  }

  @Test
  public void getUserImage() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      expectedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/1/image")
        .then().statusCode(201).contentType(ContentType.JSON);

    given()
        .cookie("AuthToken", authToken)
        .when().post("auth/logout")
        .then().statusCode(200).contentType(ContentType.JSON);

    byte[] actualImage = given()
        .header("Content-Type", "application/json")
        .when().get("users/1/image")
        .then().statusCode(200).contentType(MediaType.IMAGE_JPEG_VALUE)
        .extract().asByteArray();

    assertArrayEquals(expectedImage, actualImage);
  }

  @Test
  public void getVoidUserImage() throws IOException {
    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/empty-profile-image.jpg")) {
      expectedImage = imageResource.readAllBytes();
    }

    byte[] actualImage = given()
        .header("Content-Type", "application/json")
        .when().get("users/1/image")
        .then().statusCode(200).contentType(MediaType.IMAGE_JPEG_VALUE)
        .extract().asByteArray();

    assertArrayEquals(expectedImage, actualImage);
  }

  @Test
  public void registerAndSendEmail() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "register",
              "surname": "user",
              "username": "register.user",
              "address" : "c/ example 3",
              "email": "register.user@example.com",
              "password": "R3gister_user_pass"
            }
            """)
        .when().post("auth/register")
        .then().statusCode(201).contentType(ContentType.JSON)
        .body("id", notNullValue())
        .body("name", equalTo("register"))
        .body("surname", equalTo("user"))
        .body("username", equalTo("register.user"))
        .body("address", equalTo("c/ example 3"))
        .body("email", equalTo("register.user@example.com"))
        .body("roles[0]", equalTo("REGISTERED_USER"));

    verify(emailService, times(1)).sendWelcomeEmail(any(), any());
  }

  @Test
  public void registerFailedWithoutSendingEmail() {
      given()
          .header("Content-Type", "application/json")
          .body("""
              {
                "name": "user",
                "surname": "example",
                "username": "user_example",
                "address" : "c/example_address 1",
                "email": "user@example.com",
                "password": "R3gister_user_pass"
              }
              """)
          .when().post("auth/register")
          .then().statusCode(400).contentType(ContentType.JSON)
          .body("status", equalTo(400))
          .body("message", containsString("El nombre de usuario ya existe."))
          .body("message", containsString("El email ya existe."));

      verify(emailService, never()).sendWelcomeEmail(any(), any());
  }

  @Test
  public void registerVoidCredentials() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "",
              "surname": "",
              "username": "",
              "address" : "",
              "email": "",
              "password": ""
            }
            """)
        .when().post("auth/register")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo(
            "Validación fallida:\n• El nombre es obligatorio.\n• El apellido es obligatorio.\n• La dirección es obligatoria.\n• El nombre de usuario es obligatorio.\n• El email es obligatorio.\n• La contraseña es obligatoria."));
  }

  @Test
  public void registerNullCredentials() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": null,
              "surname": null,
              "username": null,
              "address" : null,
              "email": null,
              "password": null
            }
            """)
        .when().post("auth/register")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo(
            "Validación fallida:\n• El nombre es obligatorio.\n• El apellido es obligatorio.\n• La dirección es obligatoria.\n• El nombre de usuario es obligatorio.\n• El email es obligatorio.\n• La contraseña es obligatoria."));
  }

  @Test
  public void registerExistingCredentials() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "user",
              "surname": "example",
              "username": "user_example",
              "address" : "c/example_address 1",
              "email": "user@example.com",
              "password": "R3gister_user_pass"
            }
            """)
        .when().post("auth/register")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo("Validación fallida:\n• El nombre de usuario ya existe.\n• El email ya existe."));
  }

  @Test
  public void registerBadFormatCredentials() {
    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "registerUser",
              "surname": "example",
              "username": "register.user.example",
              "address" : "c/example_address 5",
              "email": "test@email",
              "password": "pass"
            }
            """)
        .when().post("auth/register")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo(
            "Validación fallida:\n• El formato del email no es válido. Debe seguir el formato: ejemplo@dominio.com.\n• La contraseña debe tener al menos 8 caracteres, incluir una mayúscula, una minúscula, un número y un carácter especial (@$!%*?&-_)."));
  }

  @Test
  public void postImageAsNoLoggedIn() throws IOException {
    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      expectedImage = imageResource.readAllBytes();
    }

    given()
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/1/image")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void postOwnImage() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      expectedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/1/image")
        .then().statusCode(201).contentType(ContentType.JSON);
  }

  @Test
  public void postOtherUserImageAsNoAdmin() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      expectedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/2/image")
        .then().statusCode(403).contentType(ContentType.JSON)
        .body("status", equalTo(403))
        .body("error", equalTo("Forbidden"));
  }

  @Test
  public void postImagesAsAdmin() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] expectedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      expectedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/1/image")
        .then().statusCode(201).contentType(ContentType.JSON);

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", expectedImage, "image/png")
        .when().post("users/2/image")
        .then().statusCode(201).contentType(ContentType.JSON);
  }

  @Test
  public void postImageWithInvalidFile() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] invalidTypeImage = new byte[1024];

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "test.txt", invalidTypeImage, "text/plain")
        .when().post("users/1/image")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo("El tipo de archivo no es válido. Solo se permiten imágenes JPEG, PNG y WebP."));
  }

  @Test
  public void putUserImageAsNoLoggedIn() throws IOException {
    byte[] updatedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      updatedImage = imageResource.readAllBytes();
    }

    given()
        .multiPart("imageFile", "user.png", updatedImage, "image/png")
        .when().put("users/1/image")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void putOwnImage() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] updatedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      updatedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", updatedImage, "image/png")
        .when().put("users/1/image")
        .then().statusCode(201).contentType(ContentType.JSON);
  }

  @Test
  public void putOtherUserImageAsNoAdmin() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] updatedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      updatedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", updatedImage, "image/png")
        .when().put("users/2/image")
        .then().statusCode(403).contentType(ContentType.JSON)
        .body("error", equalTo("Forbidden"));
  }

  @Test
  public void putUsersImagesAsAdmin() throws IOException {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    byte[] updatedImage;
    try (InputStream imageResource = getClass().getResourceAsStream("/sample_images/user.png")) {
      updatedImage = imageResource.readAllBytes();
    }

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user.png", updatedImage, "image/png")
        .when().put("users/1/image")
        .then().statusCode(201).contentType(ContentType.JSON);

    given()
        .cookie("AuthToken", authToken)
        .multiPart("imageFile", "user2.jpg", updatedImage, "image/jpeg")
        .when().put("users/2/image")
        .then().statusCode(201).contentType(ContentType.JSON);
  }

  @Test
  public void deleteUserAsNotLoggedIn() {

    given()
        .when().delete("users/1")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("status", equalTo(401))
        .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void deleteOwnUser() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().delete("users/1")
        .then().statusCode(200);

    given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void deleteOtherUserAsNoAdmin() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().delete("users/2")
        .then().statusCode(403).contentType(ContentType.JSON)
        .body("error", equalTo("Forbidden"));
  }

  @Test
  public void deleteUsersAsAdmin() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().delete("users/1")
        .then().statusCode(200);

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().delete("users/2")
        .then().statusCode(200);

    given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));

    given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));

  }

  @Test
  public void deleteNoExistingUser() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .header("Content-Type", "application/json")
        .cookie("AuthToken", authToken)
        .when().delete("users/99")
        .then().statusCode(404)
        .body("error", equalTo("Not Found"))
        .body("message", equalTo("Usuario no encontrado."));

  }

  @Test
  public void putUserAsNoLoggedIn() {

    given()
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "user",
              "username": "update.user",
              "address" : "c/ example 3",
              "email": "update.user@example.com",
              "password": "Updat3_user_pass"
            }
            """)
        .when().put("users/1")
        .then().statusCode(401).contentType(ContentType.JSON)
        .body("error", equalTo("Unauthorized"));
  }

  @Test
  public void putOwnAccount() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "user",
              "username": "update.user",
              "address" : "c/ example 3",
              "email": "update.user@example.com",
              "password": "Updat3_user_pass"
            }
            """)
        .when().put("users/1")
        .then().statusCode(201).contentType(ContentType.JSON)
        .body("id", notNullValue())
        .body("name", equalTo("update"))
        .body("surname", equalTo("user"))
        .body("username", equalTo("update.user"))
        .body("address", equalTo("c/ example 3"))
        .body("email", equalTo("update.user@example.com"))
        .body("roles[0]", equalTo("REGISTERED_USER"));
  }

  @Test
  public void putOtherUserAccount() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "user",
              "username": "update.user",
              "address" : "c/ example 3",
              "email": "update.user@example.com",
              "password": "Updat3_user_pass"
            }
            """)
        .when().put("users/2")
        .then().statusCode(403).contentType(ContentType.JSON)
        .body("error", equalTo("Forbidden"));
  }

  @Test
  public void putUsersAccountsAsAdmin() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "user",
              "username": "update.user",
              "address" : "c/ example 3",
              "email": "update.user@example.com",
              "password": "Updat3_user_pass"
            }
            """)
        .when().put("users/1")
        .then().statusCode(201).contentType(ContentType.JSON)
        .body("id", notNullValue())
        .body("name", equalTo("update"))
        .body("surname", equalTo("user"))
        .body("username", equalTo("update.user"))
        .body("address", equalTo("c/ example 3"))
        .body("email", equalTo("update.user@example.com"))
        .body("roles[0]", equalTo("REGISTERED_USER"));

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "admin",
              "username": "update.admin",
              "address" : "c/ example 3",
              "email": "update.admin@example.com",
              "password": "Updat3_admin_pass"
            }
            """)
        .when().put("users/2")
        .then().statusCode(201).contentType(ContentType.JSON)
        .body("id", notNullValue())
        .body("name", equalTo("update"))
        .body("surname", equalTo("admin"))
        .body("username", equalTo("update.admin"))
        .body("address", equalTo("c/ example 3"))
        .body("email", equalTo("update.admin@example.com"))
        .body("roles[0]", equalTo("REGISTERED_USER"));

  }

  @Test
  public void putNoExistingUser() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "admin@example.com",
                "password": "adminpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "update",
              "surname": "user",
              "username": "update.user",
              "address" : "c/ example 3",
              "email": "update.user@example.com",
              "password": "Updat3_user_pass"
            }
            """)
        .when().put("users/99")
        .then().statusCode(404).contentType(ContentType.JSON)
        .body("error", equalTo("Not Found"))
        .body("message", equalTo("Usuario no encontrado."));

  }

  @Test
  public void putVoidCredentials() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "",
              "surname": "",
              "username": "",
              "address" : "",
              "email": "",
              "password": ""
            }
            """)
        .when().put("users/1")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("message", equalTo(
            "Validación fallida:\n• El nombre es obligatorio.\n• El apellido es obligatorio.\n• La dirección es obligatoria.\n• El nombre de usuario es obligatorio.\n• El email es obligatorio."));
  }

  @Test
  public void putNullCredentials() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": null,
              "surname": null,
              "username": null,
              "address" : null,
              "email": null,
              "password": null
            }
            """)
        .when().put("users/1")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("message", equalTo(
            "Validación fallida:\n• El nombre es obligatorio.\n• El apellido es obligatorio.\n• La dirección es obligatoria.\n• El nombre de usuario es obligatorio.\n• El email es obligatorio."));
  }

  @Test
  public void putExistingCredentials() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "user",
              "surname": "test",
              "username": "admin_example",
              "address" : "c/example 5",
              "email": "admin@example.com",
              "password": "Updat3_pass"
            }
            """)
        .when().put("users/1")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo("Validación fallida:\n• El nombre de usuario ya existe.\n• El email ya existe."));
  }

  @Test
  public void putBadFormatCredentials() {
    String authToken = given()
        .header("Content-Type", "application/json")
        .body("""
            {
                "username": "user@example.com",
                "password": "userpass"
            }
            """)
        .when().post("auth/login")
        .then().statusCode(200).contentType(ContentType.JSON)
        .extract().cookie("AuthToken");

    given()
        .cookie("AuthToken", authToken)
        .header("Content-Type", "application/json")
        .body("""
            {
              "name": "user",
              "surname": "test",
              "username": "user_example",
              "address" : "c/example 5",
              "email": "user@example",
              "password": "pass"
            }
            """)
        .when().put("users/1")
        .then().statusCode(400).contentType(ContentType.JSON)
        .body("status", equalTo(400))
        .body("message", equalTo(
            "Validación fallida:\n• El formato del email no es válido. Debe seguir el formato: ejemplo@dominio.com.\n• La contraseña debe tener al menos 8 caracteres, incluir una mayúscula, una minúscula, un número y un carácter especial (@$!%*?&-_)."));
  }

}
