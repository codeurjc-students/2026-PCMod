package es.codeurjcstudents.pcmod.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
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

  @ParameterizedTest(name = "{0}")
  @MethodSource("equalsCases")
  void testEquals(String description, PurchaseCompletedEvent event, Object other, boolean expected) {
    assertEquals(expected, event.equals(other), description);
  }

  private static Object[][] equalsCases() {
    PurchaseCompletedEvent base = new PurchaseCompletedEvent(
      EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 3});

    return new Object[][]{
      {"same instance", base, base, true},
      {"equal array content", base, new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 3}), true},
      {"different action", base, new PurchaseCompletedEvent(
        null, "name", "email", "purchase-1", new byte[]{1, 2, 3}), false},
      {"different name", base, new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "other", "email", "purchase-1", new byte[]{1, 2, 3}), false},
      {"different email", base, new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "other", "purchase-1", new byte[]{1, 2, 3}), false},
      {"different purchase id", base, new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "other", new byte[]{1, 2, 3}), false},
      {"different array content", base, new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 4}), false},
      {"different type", base, "not an event", false}
    };
  }

  @Test
  void testHashCodeUsesInvoiceContent() {
    PurchaseCompletedEvent first = new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 3});
    PurchaseCompletedEvent second = new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 3});

    assertEquals(first.hashCode(), second.hashCode());
  }

  @Test
  void testToStringIncludesAllFieldsAndInvoiceContent() {
    PurchaseCompletedEvent event = new PurchaseCompletedEvent(
        EventAction.PURCHASE_COMPLETED, "name", "email", "purchase-1", new byte[]{1, 2, 3});

    assertEquals("PurchaseCompletedEvent[action=PURCHASE_COMPLETED, name=name, email=email, "
        + "purchaseIdString=purchase-1, invoiceData=[1, 2, 3]]", event.toString());
  }
}
