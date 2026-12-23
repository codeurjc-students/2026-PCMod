package es.codeurjcstudents.pcmod.unit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import es.codeurjcstudents.pcmod.service.EmailService;
import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Tag("server-unit")
public class EmailUnitTests {

  private JavaMailSender mailSender;
  private SpringTemplateEngine templateEngine;
  private EmailService emailService;
  private MimeMessage mimeMessage;

  @BeforeEach
  void setUp() {
    mailSender = mock(JavaMailSender.class);

    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
    resolver.setPrefix("templates/");
    resolver.setSuffix(".html");
    resolver.setTemplateMode("HTML");
    resolver.setCharacterEncoding("UTF-8");

    templateEngine = new SpringTemplateEngine();
    templateEngine.setTemplateResolver(resolver);

    mimeMessage = new MimeMessage((Session) null);
    when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

    emailService = new EmailService(mailSender, templateEngine, "test@pcmod.es");
  }

  private String extractHtmlContent(Object content) throws Exception {
    if (content == null) {
      return "";
    }
    if (content instanceof String str) {
      return str;
    }
    if (content instanceof Multipart multipart) {
      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < multipart.getCount(); i++) {
        BodyPart part = multipart.getBodyPart(i);
        if (part.isMimeType("text/html")) {
          sb.append(part.getContent().toString());
        } else if (part.isMimeType("multipart/*")) {
          sb.append(extractHtmlContent(part.getContent()));
        }
      }
      return sb.toString();
    }
    return content.toString();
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
  public void testSendWelcomeEmailBuildsAndSendsMessage() throws Exception {
    emailService.sendWelcomeEmail("testuser@example.com", "userTestName");

    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);

    mimeMessage.saveChanges();

    assertEquals("¡Bienvenido a PCMod!", mimeMessage.getSubject());

    Address[] from = mimeMessage.getFrom();
    assertEquals(1, from.length);
    assertEquals("test@pcmod.es", ((InternetAddress) from[0]).getAddress());

    Address[] to = mimeMessage.getAllRecipients();
    assertEquals(1, to.length);
    assertEquals("testuser@example.com", ((InternetAddress) to[0]).getAddress());

    String htmlPart = extractHtmlContent(mimeMessage.getContent());
    assertTrue(htmlPart.contains("userTestName"));
    assertTrue(htmlPart.contains("cid:logoImage"));
  }


  @Test
  public void testSendWelcomeEmailDoesNotThrowWhenSendingFails() {
    doThrow(new MailSendException("Simulated error")).when(mailSender).send(any(MimeMessage.class));

    assertDoesNotThrow(() -> emailService.sendWelcomeEmail("testuser@example.com", "userTestName"));
    verify(mailSender).send(mimeMessage);
  }

  @Test
  public void testSendPurchaseConfirmationEmailBuildsAndSendsMessage() throws Exception {

    byte[] expectedBytes = {1, 2, 3};

    emailService.sendPurchaseConfirmationEmail("testuser@example.com", "userTestName", "#1", expectedBytes);

    verify(mailSender).createMimeMessage();
    verify(mailSender).send(mimeMessage);

    mimeMessage.saveChanges();

    assertEquals("PCMod - Compra completada: #1", mimeMessage.getSubject());

    Address[] from = mimeMessage.getFrom();
    assertEquals(1, from.length);
    assertEquals("test@pcmod.es", ((InternetAddress) from[0]).getAddress());

    Address[] to = mimeMessage.getAllRecipients();
    assertEquals(1, to.length);
    assertEquals("testuser@example.com", ((InternetAddress) to[0]).getAddress());

    String htmlPart = extractHtmlContent(mimeMessage.getContent());
    assertTrue(htmlPart.contains("userTestName"));
    assertTrue(htmlPart.contains("cid:logoImage"));

    BodyPart attachment = findPartWithFileName((Multipart) mimeMessage.getContent(), "factura");
    assertNotNull(attachment);
    assertArrayEquals(expectedBytes, attachment.getInputStream().readAllBytes());
  }


  @Test
  public void testSendPurchaseConfirmationEmailDoesNotThrowWhenSendingFails() {
    doThrow(new MailSendException("Simulated error")).when(mailSender).send(any(MimeMessage.class));

    assertDoesNotThrow(() -> emailService.sendPurchaseConfirmationEmail("testuser@example.com", "userTestName", "#1", new byte[]{1, 2, 3}));
    verify(mailSender).send(mimeMessage);
  }
}
