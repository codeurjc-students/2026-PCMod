package es.codeurjcstudents.pcmod.events;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import es.codeurjcstudents.pcmod.service.EmailService;

@Component
public class RegisterEventListener {
  
  private final EmailService emailService;

  public RegisterEventListener(EmailService emailService) {
    this.emailService = emailService;
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handleUserRegistered(RegisterEvent event) {
    if (event.action() == EventAction.USER_CREATED) {
      emailService.sendWelcomeEmail(event.email(), event.name());
    }
  }
}
