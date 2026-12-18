package es.codeurjcstudents.pcmod.unit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.RegisterEvent;
import es.codeurjcstudents.pcmod.events.RegisterEventListener;
import es.codeurjcstudents.pcmod.service.EmailService;

@Tag("server-unit")
public class RegisterEventListenerUnitTests {

  private EmailService emailService;
  private RegisterEventListener listener;

  @BeforeEach
  void setUp() {
    emailService = mock(EmailService.class);
    listener = new RegisterEventListener(emailService);
  }

  @Test
  public void testHandleUserRegisteredSendsWelcomeEmailWhenUserCreated() {
    RegisterEvent event = new RegisterEvent(EventAction.USER_CREATED, "userTestName", "testuser@example.com");

    listener.handleUserRegistered(event);

    verify(emailService).sendWelcomeEmail("testuser@example.com", "userTestName");
  }

  @Test
  public void testHandleUserRegisteredDoesNothingWhenActionIsNotUserCreated() {
    RegisterEvent event = new RegisterEvent(null, "userTestName", "testuser@example.com");

    listener.handleUserRegistered(event);

    verify(emailService, never()).sendWelcomeEmail(any(), any());
  }
}
