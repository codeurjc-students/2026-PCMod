package es.codeurjcstudents.pcmod.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.TemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

  private static final Logger log = LoggerFactory.getLogger(EmailService.class);
  private static final String LOGO_CID = "logoImage";

  private final JavaMailSender mailSender;
  private final TemplateEngine templateEngine;
  private final String fromAddress;

  public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine, @Value("${MAIL_EMAIL}") String fromAddress) {
    this.mailSender = mailSender;
    this.templateEngine = templateEngine;
    this.fromAddress = fromAddress;
  }

  public void sendWelcomeEmail(String to, String name) {
    MimeMessage mimeMessage = mailSender.createMimeMessage();

    try {
      MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
      helper.setFrom(fromAddress);
      helper.setTo(to);
      helper.setSubject("¡Bienvenido a PCMod!");

      Context context = new Context();
      context.setVariable("name", name);
      context.setVariable("logoCid", LOGO_CID);

      String htmlContent = templateEngine.process("email-welcome", context);
      helper.setText(htmlContent, true);

      ClassPathResource logoResource = new ClassPathResource("static/Full_Logo.png");
      helper.addInline(LOGO_CID, logoResource);

      mailSender.send(mimeMessage);
    } catch (MessagingException | MailException ex) {
      log.error("Error al enviar el correo de bienvenida a {}", to, ex);
    }
  }

  public void sendPurchaseConfirmationEmail(String to, String name, String purchaseIdString, byte[] invoiceData) {
    MimeMessage mimeMessage = mailSender.createMimeMessage();

    try {
      MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
      helper.setFrom(fromAddress);
      helper.setTo(to);
      helper.setSubject("PCMod - Compra completada: " + purchaseIdString);

      Context context = new Context();
      context.setVariable("name", name);
      context.setVariable("purchaseIdString", purchaseIdString);
      context.setVariable("logoCid", LOGO_CID);

      String htmlContent = templateEngine.process("email-purchase-confirmation", context);
      helper.setText(htmlContent, true);

      ClassPathResource logoResource = new ClassPathResource("static/Full_Logo.png");
      helper.addInline(LOGO_CID, logoResource);

      if (invoiceData != null && invoiceData.length > 0) {
        String fileName = "factura-" + purchaseIdString.replace("#", "").replace("/", "-") + ".pdf";
        helper.addAttachment(fileName, new ByteArrayResource(invoiceData), "application/pdf");
      }

      mailSender.send(mimeMessage);
    } catch (MessagingException | MailException ex) {
      log.error("Error al enviar el correo de confirmación de compra a {}", to, ex);
    }
  }
}
