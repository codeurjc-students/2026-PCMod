package es.codeurjcstudents.pcmod.unit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.PurchaseCompletedEvent;
import es.codeurjcstudents.pcmod.events.PurchaseEventListener;
import es.codeurjcstudents.pcmod.service.EmailService;

@Tag("server-unit")
public class PurchaseEventListenerUnitTests {

  private EmailService emailService;
  private PurchaseEventListener listener;

  @BeforeEach
  void setUp() {
    emailService = mock(EmailService.class);
    listener = new PurchaseEventListener(emailService);
  }

  @Test
  public void testHandlePurchaseCompletedSendsConfirmationEmail() {
    PurchaseCompletedEvent event = new PurchaseCompletedEvent(EventAction.PURCHASE_COMPLETED, "userTestName", "testuser@example.com",
       "#1", new byte[]{1, 2, 3});

    listener.handlePurchaseCompleted(event);

    verify(emailService).sendPurchaseConfirmationEmail("testuser@example.com", "userTestName", "#1", new byte[]{1, 2, 3});
  }

  @Test
  public void testHandlePurchaseCompletedDoesNothingWhenActionIsNotPurchaseCompleted() {
    PurchaseCompletedEvent event = new PurchaseCompletedEvent(null, "userTestName", "testuser@example.com", "#1", new byte[]{1, 2, 3});

    listener.handlePurchaseCompleted(event);

    verify(emailService, never()).sendPurchaseConfirmationEmail(any(), any(), any(), any());
  }
}
