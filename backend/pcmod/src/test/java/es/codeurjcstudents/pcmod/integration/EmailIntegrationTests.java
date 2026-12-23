package es.codeurjcstudents.pcmod.integration;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import es.codeurjcstudents.pcmod.service.EmailService;
import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Tag("server-integration")
@SpringBootTest
@Testcontainers
public class EmailIntegrationTests {

  @Container
  private static final MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:8.4")
      .withDatabaseName("TestDB")
      .withUsername("TestDBUser")
      .withPassword("TestDBPassword");

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url",
        () -> mysqlContainer.getJdbcUrl() + "?useSSL=false&allowPublicKeyRetrieval=true");
    registry.add("spring.datasource.username", mysqlContainer::getUsername);
    registry.add("spring.datasource.password", mysqlContainer::getPassword);
    registry.add("spring.datasource.driver-class-name", mysqlContainer::getDriverClassName);

    registry.add("spring.mail.host", () -> "localhost");
    registry.add("spring.mail.port", () -> "2525");
    registry.add("spring.mail.username", () -> "dummy");
    registry.add("spring.mail.password", () -> "dummy");
    registry.add("MAIL_EMAIL", () -> "ci@pcmod.invalid");
  }

  @Autowired
  private EmailService emailService;

  @MockitoBean
  private JavaMailSender mailSender;

  private MimeMessage mimeMessage;

  @BeforeEach
  void setUp() {
    mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
  }

  private String extractHtmlContent(Object content) throws Exception {
    if (content instanceof String text) {
      return text;
    }
    if (content instanceof Multipart multipart) {
      for (int i = 0; i < multipart.getCount(); i++) {
        BodyPart part = multipart.getBodyPart(i);
        if (part.isMimeType("text/html")) {
          return part.getContent().toString();
        }
        String nested = extractHtmlContent(part.getContent());
        if (!nested.isBlank()) {
          return nested;
        }
      }
    }
    return "";
  }

  private BodyPart findPartWithFileName(Multipart multipart, String fileName) throws Exception {
    for (int i = 0; i < multipart.getCount(); i++) {
      BodyPart part = multipart.getBodyPart(i);
      String partFileName = part.getFileName();
      if (partFileName != null && partFileName.contains(fileName)) {
        return part;
      }
      if (part.isMimeType("multipart/*")) {
        BodyPart nestedMatch = findPartWithFileName((Multipart) part.getContent(), fileName);
        if (nestedMatch != null) {
          return nestedMatch;
        }
      }
    }
    return null;
  }

  @Test
  void sendWelcomeEmailBuildAndSendMessage() throws Exception {
    emailService.sendWelcomeEmail("testuser@example.com", "userTestName");

    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);

    mimeMessage.saveChanges();

    assertEquals("¡Bienvenido a PCMod!", mimeMessage.getSubject());

    Address[] from = mimeMessage.getFrom();
    assertEquals(1, from.length);
    assertEquals("ci@pcmod.invalid", ((InternetAddress) from[0]).getAddress());

    Address[] to = mimeMessage.getAllRecipients();
    assertEquals(1, to.length);
    assertEquals("testuser@example.com", ((InternetAddress) to[0]).getAddress());

    String htmlPart = extractHtmlContent(mimeMessage.getContent());
    assertFalse(htmlPart.isBlank());
    assertTrue(htmlPart.contains("userTestName"));
    assertTrue(htmlPart.contains("cid:logoImage"));
  }

  @Test
  void senWelcomeEmailDoesNotThrowWhenSendingFails() {
    doThrow(new MailSendException("Simulated error")).when(mailSender).send(any(MimeMessage.class));

    assertDoesNotThrow(() -> emailService.sendWelcomeEmail("testuser@example.com", "userTestName"));
    verify(mailSender).send(mimeMessage);
  }

  @Test
  void sendPurchaseConfirmationEmailBuildAndSendMessage() throws Exception {
    byte[] expected = {1, 2, 3};

    emailService.sendPurchaseConfirmationEmail("testuser@example.com", "userTestName", "#1", expected);

    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);

    mimeMessage.saveChanges();

    assertEquals("PCMod - Compra completada: #1", mimeMessage.getSubject());

    Address[] from = mimeMessage.getFrom();
    assertEquals(1, from.length);
    assertEquals("ci@pcmod.invalid", ((InternetAddress) from[0]).getAddress());

    Address[] to = mimeMessage.getAllRecipients();
    assertEquals(1, to.length);
    assertEquals("testuser@example.com", ((InternetAddress) to[0]).getAddress());

    String htmlPart = extractHtmlContent(mimeMessage.getContent());
    assertFalse(htmlPart.isBlank());
    assertTrue(htmlPart.contains("userTestName"));
    assertTrue(htmlPart.contains("cid:logoImage"));

    BodyPart attachment = findPartWithFileName((Multipart) mimeMessage.getContent(), "factura");
    assertNotNull(attachment);
    assertArrayEquals(expected, attachment.getInputStream().readAllBytes());
  }

  @Test
  void sendPurchaseConfirmationEmailDoesNotThrowWhenSendingFails() {
    doThrow(new MailSendException("Simulated error")).when(mailSender).send(any(MimeMessage.class));

    assertDoesNotThrow(() -> emailService.sendPurchaseConfirmationEmail("testuser@example.com", "userTestName", "#1", new byte[]{1, 2, 3}));
    verify(mailSender).send(mimeMessage);
  }
}
