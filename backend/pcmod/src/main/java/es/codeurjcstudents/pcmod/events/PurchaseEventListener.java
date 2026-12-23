package es.codeurjcstudents.pcmod.events;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import es.codeurjcstudents.pcmod.service.EmailService;

@Component
public class PurchaseEventListener {

  private final EmailService emailService;

  public PurchaseEventListener(EmailService emailService) {
    this.emailService = emailService;
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handlePurchaseCompleted(PurchaseCompletedEvent event) {
    if (event.action() == EventAction.PURCHASE_COMPLETED) {
      emailService.sendPurchaseConfirmationEmail(event.email(), event.name(), event.purchaseIdString(), event.invoiceData());
    }
  }
}
