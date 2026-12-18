package es.codeurjcstudents.pcmod.integration;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.RegisterEvent;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.UsersRepository;
import es.codeurjcstudents.pcmod.service.EmailService;
import es.codeurjcstudents.pcmod.service.UsersService;

@Tag("server-integration")
@SpringBootTest
@Testcontainers
@Import(UsersIntegrationTests.EventRecorderConfig.class)
public class UsersIntegrationTests {

  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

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

  @TestConfiguration
  static class EventRecorderConfig {
    @Bean
    EventRecorder eventRecorder() {
      return new EventRecorder();
    }
  }

  static class EventRecorder {
    private final List<RegisterEvent> events = new CopyOnWriteArrayList<>();

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRegisterEvent(RegisterEvent event) {
      events.add(event);
    }

    List<RegisterEvent> getEvents() {
      return events;
    }

    void clear() {
      events.clear();
    }
  }

  @Autowired
  private UsersService usersService;

  @Autowired
  private UsersRepository usersRepository;

  @Autowired
  private EventRecorder eventRecorder;

  @MockitoBean
  private EmailService emailService;

  @BeforeEach
  void setUp() {
    SecurityContextHolder.clearContext();
    eventRecorder.clear();
    usersRepository.deleteAll();
    usersRepository.save(new User("user1", "test", "userTest1", "c/testaddress", "testuser1@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER"));
    usersRepository.save(new User("admin", "test", "adminTest1", "c/testaddress", "testadmin1@example.com",
        passwordEncoder.encode("adminpass"), "REGISTERED_USER", "ADMIN"));
  }

  @Test
  void getUser() {
    User user = usersRepository.save(new User("user3", "test", "userTest3", "c/testaddress", "testuser3@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER"));

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User loadedUser = usersService.getUser(user.getId());

    assertEquals("user3", loadedUser.getName());
    assertEquals("test", loadedUser.getSurname());
    assertEquals("userTest3", loadedUser.getUsername());
    assertEquals("c/testaddress", loadedUser.getAddress());
    assertEquals("testuser3@example.com", loadedUser.getEmail());
    assertDoesNotThrow(() -> usersService.getUser(user.getId()));

  }

  @Test 
  void getNonExistingUser() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    assertThrows(ResponseStatusException.class, () -> usersService.getUser(99L));

  }

  @Test
  void getUserAsNotLoggedIn() {

    assertThrows(ResponseStatusException.class, () -> usersService.getUser(1L));

  }

  @Test
  void getOwnUser() {
    User user = usersRepository.save(new User("user3", "test", "userTest3", "c/testaddress", "testuser3@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER"));

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    assertDoesNotThrow(() -> usersService.getUser(user.getId()));

  }

  @Test
  void getOtherUserAsLoggedIn() {
    User user = usersRepository.save(new User("user3", "test", "userTest3", "c/testaddress", "testuser3@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER"));

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    assertThrows(ResponseStatusException.class, () -> usersService.getUser(2L));

  }

  @Test
  void getUsersAsAdmin() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    assertDoesNotThrow(() -> usersService.getUser(user.getId()));
    assertDoesNotThrow(() -> usersService.getUser(admin.getId()));

  }

  @Test
  void getNoExistingUser() {

    assertThrows(ResponseStatusException.class, () -> usersService.getUser(99L));

  }

  @Test 
  void getAllUsersAsNoLoggedIn() {
    Pageable pageable = Pageable.ofSize(10).withPage(0);
    assertThrows(AuthenticationCredentialsNotFoundException.class, () -> usersService.findAll(pageable));
  }

  @Test
  void getAllOrdersAsLoggedInNoAdmin() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Pageable pageable = Pageable.ofSize(10).withPage(0);
    assertThrows(AuthorizationDeniedException.class, () -> usersService.findAll(pageable));
  }

  @Test 
  void getAllUsersAsAdmin() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    Pageable pageable = Pageable.ofSize(10).withPage(0);
    Page<User> orders = assertDoesNotThrow(() -> usersService.findAll(pageable));
    
    assertEquals(2, orders.getNumberOfElements());
  }

  @Test
  void getUserImage() throws IOException, SQLException {
    Resource expectedImage = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile imageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        expectedImage.getInputStream());

    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    usersService.addUserImage(user.getId(), imageFile);

    SecurityContextHolder.clearContext();

    Resource actualImage = usersService.getImageFile(user.getId());

    assertArrayEquals(expectedImage.getInputStream().readAllBytes(), actualImage.getInputStream().readAllBytes());

  }

  @Test
  void getUserVoidImage() throws IOException, SQLException {
    Resource expectedImage = new ClassPathResource("/sample_images/empty-profile-image.jpg");

    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    Resource actualImage = usersService.getImageFile(user.getId());

    assertArrayEquals(expectedImage.getInputStream().readAllBytes(), actualImage.getInputStream().readAllBytes());
  }

  @Test
  void register() {
    User newUser = new User("user", "test", "userTest2", "c/testAddress", "testuser2@example.com", null,
        "REGISTERED_USER");
    User savedUser = usersService.register(newUser, "R3gister_Test_Pass");

    assertEquals(newUser.getName(), savedUser.getName());
    assertEquals(newUser.getSurname(), savedUser.getSurname());
    assertEquals(newUser.getUsername(), savedUser.getUsername());
    assertEquals(newUser.getAddress(), savedUser.getAddress());
    assertEquals(newUser.getEmail(), savedUser.getEmail());
    assertTrue(savedUser.getRoles().contains("REGISTERED_USER"));
    assertFalse(savedUser.getRoles().contains("ADMIN"));
    assertEquals(3, usersRepository.count());

  }

  @Test
  void registerVoidCredentials() {
    User newUser = new User("", "", "", "", "", "", "");

    assertThrows(ResponseStatusException.class, () -> usersService.register(newUser, ""));
    assertEquals(2, usersRepository.count());
  }

  @Test
  void registerNullCredentials() {
    User newUser = new User(null, null, null, null, null, null, "");

    assertThrows(ResponseStatusException.class, () -> usersService.register(newUser, null));
    assertEquals(2, usersRepository.count());
  }

  @Test
  void registerExistingCredentials() {
    User newUser = new User("user", "test", "userTest1", "c/testAddress", "testuser1@example.com", null,
        "REGISTERED_USER");

    assertThrows(ResponseStatusException.class, () -> usersService.register(newUser, "R3gister_Test_Pass"));
    assertEquals(2, usersRepository.count());
  }

  @Test
  void registerBadFormatCredentials() {
    User newUser = new User("user", "test", "userTest", "c/testAddress", "test@example", null,
        "REGISTERED_USER");

    assertThrows(ResponseStatusException.class, () -> usersService.register(newUser, "pass"));
    assertEquals(2, usersRepository.count());
  }

  @Test
  void RegisterPublishEvent() throws InterruptedException {
    User newUser = new User("user", "test", "userTest2", "c/testAddress", "testuser2@example.com", null,
        "REGISTERED_USER");

    User savedUser = usersService.register(newUser, "R3gister_Test_Pass");

    assertEquals("user", savedUser.getName());
    assertEquals("testuser2@example.com", savedUser.getEmail());

    long deadline = System.currentTimeMillis() + 3000;
    while (eventRecorder.getEvents().isEmpty() && System.currentTimeMillis() < deadline) {
      Thread.sleep(50);
    }

    assertEquals(1, eventRecorder.getEvents().size());
    assertEquals(EventAction.USER_CREATED, eventRecorder.getEvents().get(0).action());
    assertEquals("user", eventRecorder.getEvents().get(0).name());
    assertEquals("testuser2@example.com", eventRecorder.getEvents().get(0).email());
  }

  @Test
  void InvalidCredentialsRegisterDoesNotPublichEvent() throws InterruptedException {
    User invalidUser = new User("user", "test", "userTest2", "c/testAddress", "testuser2@example.com", null,
        "REGISTERED_USER");

    assertThrows(ResponseStatusException.class, () -> usersService.register(invalidUser, "errorPass"));

    Thread.sleep(300);
    assertTrue(eventRecorder.getEvents().isEmpty());
  }

  @Test
  void validateUser() {
    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        null, "");

    List<String> errors = usersService.validateUser(user, "R3gister_Test_Pass", null);

    assertTrue(errors.isEmpty());

  }

  @Test
  void validateVoidCredentials() {
    User user = new User("", "", "", "", "",
        null, "");

    List<String> errors = usersService.validateUser(user, "", null);

    assertTrue(errors.contains("El nombre es obligatorio."));
    assertTrue(errors.contains("El apellido es obligatorio."));
    assertTrue(errors.contains("El nombre de usuario es obligatorio."));
    assertTrue(errors.contains("La dirección es obligatoria."));
    assertTrue(errors.contains("El email es obligatorio."));
    assertTrue(errors.contains("La contraseña es obligatoria."));

  }

  @Test
  void validateNullCredentials() {
    User user = new User(null, null, null, null, null,
        null, "");

    List<String> errors = usersService.validateUser(user, null, null);

    assertTrue(errors.contains("El nombre es obligatorio."));
    assertTrue(errors.contains("El apellido es obligatorio."));
    assertTrue(errors.contains("El nombre de usuario es obligatorio."));
    assertTrue(errors.contains("La dirección es obligatoria."));
    assertTrue(errors.contains("El email es obligatorio."));
    assertTrue(errors.contains("La contraseña es obligatoria."));

  }

  @Test
  void validateExistingCredentials() {
    User user = new User("user", "test", "userTest1", "c/testaddress", "testuser1@example.com",
        null, "");

    List<String> errors = usersService.validateUser(user, "R3gister_Test_Pass", null);

    assertTrue(errors.contains("El nombre de usuario ya existe."));
    assertTrue(errors.contains("El email ya existe."));

  }

  @Test
  void validateBadFormatCredentials() {
    User user = new User("user", "test", "userTest", "c/testaddress", "test@email",
        null, "");

    List<String> errors = usersService.validateUser(user, "pass", null);

    assertTrue(errors.contains("El formato del email no es válido. Debe seguir el formato: ejemplo@dominio.com."));
    assertTrue(errors.contains(
        "La contraseña debe tener al menos 8 caracteres, incluir una mayúscula, una minúscula, un número y un carácter especial (@$!%*?&-_)."));

  }

  @Test
  void addImageAsNonRegisteredUser() throws IOException {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    Resource resource = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile imageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        resource.getInputStream());

    assertThrows(AuthenticationCredentialsNotFoundException.class,
        () -> usersService.addUserImage(user.getId(), imageFile));

  }

  @Test
  void addOwnImage() throws IOException, SQLException {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Resource expectedImage = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile imageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        expectedImage.getInputStream());

    Image savedImage = usersService.addUserImage(user.getId(), imageFile);

    assertArrayEquals(expectedImage.getInputStream().readAllBytes(),
        savedImage.getImageFile().getBinaryStream().readAllBytes());

  }

  @Test
  void addOtherUserImageAsNoAdmin() throws IOException {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Resource expectedImage = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile imageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        expectedImage.getInputStream());

    assertThrows(AuthorizationDeniedException.class, () -> usersService.addUserImage(2L, imageFile));

  }

  @Test
  void addImagesAsAdmin() throws IOException, SQLException {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    Resource expectedImage = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile imageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        expectedImage.getInputStream());

    Image savedUserImage = usersService.addUserImage(user.getId(), imageFile);

    assertArrayEquals(expectedImage.getInputStream().readAllBytes(),
        savedUserImage.getImageFile().getBinaryStream().readAllBytes());

    Image savedAdminImage = usersService.addUserImage(admin.getId(), imageFile);

    assertArrayEquals(expectedImage.getInputStream().readAllBytes(),
        savedAdminImage.getImageFile().getBinaryStream().readAllBytes());

  }

  @Test
  void postImageWithInvalidFile() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    MockMultipartFile invalidTypeImage = new MockMultipartFile(
        "image", "image.txt", "text/plain", new byte[1024]);

    assertThrows(ResponseStatusException.class, () -> usersService.addUserImage(user.getId(), invalidTypeImage));

  }

  @Test
  void updateOwnImage() throws IOException, SQLException {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Resource originalResource = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile originalImageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        originalResource.getInputStream());
    usersService.addUserImage(user.getId(), originalImageFile);

    Resource newResource = new ClassPathResource("/sample_images/user2.jpg");
    MockMultipartFile newImageFile = new MockMultipartFile("imageFile", "user2.jpg", "image/jpeg",
        newResource.getInputStream());
    Image newImage = usersService.addUserImage(user.getId(), newImageFile);

    assertNotEquals(originalResource.getInputStream().readAllBytes(),
        newImage.getImageFile().getBinaryStream().readAllBytes());

  }

  @Test
  void updateOtherUserImageAsNoAdmin() throws IOException {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    User otherUser = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User
                .withUsername(otherUser.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    Resource originalResource = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile originalImageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        originalResource.getInputStream());
    usersService.addUserImage(otherUser.getId(), originalImageFile);

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User
                .withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Resource newResource = new ClassPathResource("/sample_images/user2.jpg");
    MockMultipartFile newImageFile = new MockMultipartFile("imageFile", "user2.jpg", "image/jpg",
        newResource.getInputStream());

    assertThrows(AuthorizationDeniedException.class, () -> usersService.addUserImage(otherUser.getId(), newImageFile));

  }

  @Test
  void updateImagesAsAdmin() throws IOException, SQLException {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    Resource originalResource = new ClassPathResource("/sample_images/user.png");
    MockMultipartFile originalImageFile = new MockMultipartFile("imageFile", "user.png", "image/png",
        originalResource.getInputStream());

    Image originalUserImage = usersService.addUserImage(user.getId(), originalImageFile);
    Image originalAdminImage = usersService.addUserImage(admin.getId(), originalImageFile);

    Resource newResource = new ClassPathResource("/sample_images/user2.jpg");
    MockMultipartFile newImageFile = new MockMultipartFile("imageFile", "user2.jpg", "image/jpeg",
        newResource.getInputStream());

    Image newUserImage = usersService.addUserImage(user.getId(), newImageFile);
    Image newAdminImage = usersService.addUserImage(admin.getId(), newImageFile);

    assertNotEquals(originalUserImage.getImageFile().getBinaryStream().readAllBytes(),
        newUserImage.getImageFile().getBinaryStream().readAllBytes());
    assertNotEquals(originalAdminImage.getImageFile().getBinaryStream().readAllBytes(),
        newAdminImage.getImageFile().getBinaryStream().readAllBytes());

  }

  @Test
  void deleteUserAsNotLoggedIn() {
    assertThrows(AuthenticationCredentialsNotFoundException.class, () -> usersService.deleteUser(1L));
    assertEquals(2, usersRepository.count());
  }

  @Test
  void deleteOwnUser() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    assertDoesNotThrow(() -> usersService.deleteUser(user.getId()));
    assertEquals(1, usersRepository.count());

  }

  @Test
  void deleteOtherUserAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    assertThrows(AuthorizationDeniedException.class, () -> usersService.deleteUser(2L));
    assertEquals(2, usersRepository.count());

  }

  @Test
  void deleteUsersAsAdmin() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    assertDoesNotThrow(() -> usersService.deleteUser(user.getId()));
    assertDoesNotThrow(() -> usersService.deleteUser(admin.getId()));
    assertEquals(0, usersRepository.count());

  }

  @Test
  void deleteNoExistingUser() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    assertThrows(ResponseStatusException.class, () -> usersService.deleteUser(999L));
    assertEquals(2, usersRepository.count());

  }

  @Test
  void updateAsNonRegisteredUser() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();

    User updatedUser = new User("updatedName", "updatedSurname", "updatedUser", "c/testaddressUpdate",
        "testuserUpdated@example.com",
        null, "REGISTERED_USER");

    assertThrows(AuthenticationCredentialsNotFoundException.class,
        () -> usersService.updateUser(updatedUser, "Updat3_Test", user.getId()));

  }

  @Test
  void updateOwnUserAccount() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User("updatedName", "updatedSurname", "updatedUser", "c/testaddressUpdate",
        "testuserUpdated@example.com",
        null, "REGISTERED_USER");
    user = usersService.updateUser(updatedUser, "Updat3_Test_Pass", user.getId());

    assertEquals("updatedName", user.getName());
    assertEquals("updatedSurname", user.getSurname());
    assertEquals("updatedUser", user.getUsername());
    assertEquals("c/testaddressUpdate", user.getAddress());
    assertEquals("testuserUpdated@example.com", user.getEmail());
    assertTrue(user.getRoles().contains("REGISTERED_USER"));
    assertFalse(user.getRoles().contains("ADMIN"));

  }

  @Test
  void updateOtherUserAccountAsNoAdmin() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User("updatedName", "updatedSurname", "updatedUser", "c/testaddressUpdate",
        "testuserUpdated@example.com",
        null, "REGISTERED_USER");

    assertThrows(AuthorizationDeniedException.class,
        () -> usersService.updateUser(updatedUser, "Updat3_Test", admin.getId()));

  }

  @Test
  void updateUsersAccountAsAdmin() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    User updatedUser = new User("updatedUserName", "updatedUserSurname", "updatedUserUsername", "c/testaddressUpdate",
        "testUserUpdated@example.com",
        null, "REGISTERED_USER");
    user = usersService.updateUser(updatedUser, "Updat3_Test_Pass", user.getId());

    assertEquals("updatedUserName", user.getName());
    assertEquals("updatedUserSurname", user.getSurname());
    assertEquals("updatedUserUsername", user.getUsername());
    assertEquals("c/testaddressUpdate", user.getAddress());
    assertEquals("testUserUpdated@example.com", user.getEmail());
    assertTrue(user.getRoles().contains("REGISTERED_USER"));
    assertFalse(user.getRoles().contains("ADMIN"));

    User updatedAdmin = new User("updatedAdminName", "updatedAdminSurname", "updatedAdminUsername",
        "c/testaddressUpdate",
        "testAdminUpdated@example.com",
        null, "REGISTERED_USER", "ADMIN");
    admin = usersService.updateUser(updatedAdmin, "Updat3_Test_Pass", admin.getId());

    assertEquals("updatedAdminName", admin.getName());
    assertEquals("updatedAdminSurname", admin.getSurname());
    assertEquals("updatedAdminUsername", admin.getUsername());
    assertEquals("c/testaddressUpdate", admin.getAddress());
    assertEquals("testAdminUpdated@example.com", admin.getEmail());
    assertTrue(admin.getRoles().contains("REGISTERED_USER"));
    assertTrue(admin.getRoles().contains("ADMIN"));

  }

  @Test
  void updateNoExisitingUser() {
    User admin = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(admin.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    User updated = new User("updatedName", "updatedSurname", "updatedUsernameNoExisting",
        "c/testaddressUpdate",
        "testUpdatedNoExisting@example.com",
        null, "REGISTERED_USER");
    assertThrows(ResponseStatusException.class, () -> usersService.updateUser(updated, "Updat3_Test_Pass", 99L));

  }


  @Test
  void updateVoidCredentials() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User("", "", "", "", "", "", "");

    assertThrows(ResponseStatusException.class, () -> usersService.updateUser(updatedUser, "", user.getId()));

  }

  @Test
  void updateNullCredentials() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User(null, null, null, null, null, null, "");

    assertThrows(ResponseStatusException.class, () -> usersService.updateUser(updatedUser, null, user.getId()));

  }

  @Test
  void updateExistingCredentials() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User("user", "test", "adminTest1", "c/testAddress", "testadmin1@example.com", null,
        "REGISTERED_USER");

    assertThrows(ResponseStatusException.class,
        () -> usersService.updateUser(updatedUser, "Updat3_Test_Pass", user.getId()));

  }

  @Test
  void updateBadFormatCredentials() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    User updatedUser = new User("user", "test", "userTest", "c/testAddress", "test@example", null,
        "REGISTERED_USER");

    assertThrows(ResponseStatusException.class,
        () -> usersService.updateUser(updatedUser, "pass", user.getId()));

  }

  @Test
  void validateUpdateUser() {
    User originalUser = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    User modifiedUser = new User("updatedName", "updatedSurname", "updatedUsername", "updatedAddress",
        "updatedEmail@example.com",
        null, "REGISTERED_USER");

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(originalUser.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    List<String> errors = usersService.validateUser(modifiedUser, "Updat3_Test_Pass", originalUser.getId());

    assertTrue(errors.isEmpty());

  }

  @Test
  void validateUpdateExistingCredentials() {
    User originalUser = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    User modifiedUser = new User("user", "test", "userTest1", "c/testaddress", "testuser1@example.com", null, "");

    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(originalUser.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    List<String> errors = usersService.validateUser(modifiedUser, "Updat3_Test_Pass", originalUser.getId());

    assertTrue(errors.contains("El nombre de usuario ya existe."));
    assertTrue(errors.contains("El email ya existe."));

  }

}
