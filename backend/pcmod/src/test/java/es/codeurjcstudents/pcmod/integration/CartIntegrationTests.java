package es.codeurjcstudents.pcmod.integration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import es.codeurjcstudents.pcmod.enums.ComponentType;
import es.codeurjcstudents.pcmod.enums.OrderStatus;
import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.PurchaseCompletedEvent;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.CartRepository;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.OrdersRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;
import es.codeurjcstudents.pcmod.service.CartService;
import es.codeurjcstudents.pcmod.service.EmailService;
import es.codeurjcstudents.pcmod.service.OrdersService;

@Tag("server-integration")
@SpringBootTest
@Testcontainers
public class CartIntegrationTests {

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
    private final List<PurchaseCompletedEvent> events = new CopyOnWriteArrayList<>();

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCheckoutEvent(PurchaseCompletedEvent event) {
      events.add(event);
    }

    List<PurchaseCompletedEvent> getEvents() {
      return events;
    }

    void clear() {
      events.clear();
    }
  }

  @Autowired 
  private CartService cartService;
  
  @Autowired 
  private CartRepository cartRepository;

  @Autowired
  private OrdersService ordersService;

  @Autowired
  private OrdersRepository orderRepository;

  @Autowired
  private ComponentsRepository componentsRepository;

  @Autowired
  private UsersRepository usersRepository;

  @Autowired
  private EventRecorder eventRecorder;

  @MockitoBean
  private EmailService emailService;

  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  @BeforeEach
  void setUp() {
    orderRepository.deleteAll();
    cartRepository.deleteAll();
    usersRepository.deleteAll();
    componentsRepository.deleteAll();
    eventRecorder.clear();

    Component component1 = componentsRepository.save(new Component("AMD Ryzen 7 7800X3D",
        "8 núcleos y 16 hilos ideales para gaming\r\n" + //
            "96 MB de caché L3 3D V-Cache, baja latencia\r\n" + //
            "Compatible con memorias DDR5, doble canal\r\n" + //
            "Frecuencia base 4.2 GHz y turbo hasta 5.0 GHz",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5));

    Component component2 = componentsRepository.save(new Component("Intel i5 12400F",
        "Buen procesador para gaming y tareas de productividad" ,
        ComponentType.CPU, "Intel", BigDecimal.valueOf(150.00), 2));

    SecurityContextHolder.clearContext();
    User user = usersRepository.save(new User("user1", "test", "userTest1", "c/testaddress", "testuser1@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER"));
    User admin = usersRepository.save(new User("admin", "test", "adminTest1", "c/testaddress", "testadmin1@example.com",
        passwordEncoder.encode("adminpass"), "REGISTERED_USER", "ADMIN"));

    Cart cart = new Cart(user);
    user.setCart(cart);
    cart.addItem(new CartItem(cart, component1, 2));
    cartRepository.save(cart);

    Cart emptyCart = new Cart(admin);
    admin.setCart(emptyCart);
    cartRepository.save(emptyCart);
  }

  @Test
  void testGetCartAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> cartService.getCart(null));
  }

  @Test
  void testGetCartAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = assertDoesNotThrow(() -> cartService.getCart(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(1, cart.getItems().size());
  }

  @Test
  void testGetCartAsLoggedInWithoutExisitngCart() {
    User user = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    Cart cart = assertDoesNotThrow(() -> cartService.getCart(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(0, cart.getItems().size());
  }
  
  @Test 
  void testClearCartAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> cartService.clearCart(null));
  }

  @Test 
  void testClearCartAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    assertDoesNotThrow(() -> cartService.clearCart(SecurityContextHolder.getContext().getAuthentication()));
    Cart cart = assertDoesNotThrow(() -> cartService.clearCart(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(0, cart.getItems().size());
  }

  @Test 
  void testAddProductAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> cartService.addProduct(1L, 1, null));
  }

  @Test 
  void testAddProductAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    Component component = componentsRepository.findAll().get(1);
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = assertDoesNotThrow(() -> cartService.addProduct(component.getId(), 1, SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(2, cart.getItems().size());
      
  }

  @Test 
  void testAddInexistentProduct() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(99L, 1, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test 
  void testAddProductWithInvalidQuantity() {
    Component component = componentsRepository.findAll().get(1);
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(component.getId(), -5, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test
  void testAddProductThatIsAlreadyInCart() {
    Component component = componentsRepository.findAll().get(0);
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(component.getId(), 5, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test 
  void testDeleteProductAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> cartService.deleteProduct(1L, null));
  }

  @Test 
  void testDeleteProductAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    Component component = componentsRepository.findAll().get(0);
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = assertDoesNotThrow(() -> cartService.deleteProduct(component.getId(), SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(0, cart.getItems().size());
      
  }

  @Test 
  void testDeleteInexistentProduct() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    assertThrows(ResponseStatusException.class, () -> cartService.deleteProduct(99L, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test 
  void testUpdateProductAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> cartService.updateCart(new CartItem(), null  ));
  }

  @Test 
  void testUpdateProductAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = cartService.getCart(SecurityContextHolder.getContext().getAuthentication());
    CartItem cartItem = cart.getItems().get(0);
    cartItem.setQuantity(10);
    Cart returnedCart = assertDoesNotThrow(() -> cartService.updateCart(cartItem, SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(1, returnedCart.getItems().size());
    assertEquals(10, returnedCart.getItems().get(0).getQuantity());
      
  }

  @Test 
  void testUpdateBadComponentProduct() {
    Component component = componentsRepository.findAll().get(1); 
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = cartService.getCart(SecurityContextHolder.getContext().getAuthentication());
    CartItem cartItem = cart.getItems().get(0);
    cartItem.setComponent(component);
    assertThrows(ResponseStatusException.class, () -> cartService.updateCart(cartItem, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test 
  void testUpdateBadQuantityProduct() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));
    Cart cart = cartService.getCart(SecurityContextHolder.getContext().getAuthentication());
    CartItem cartItem = cart.getItems().get(0);
    cartItem.setQuantity(-1);
    assertThrows(ResponseStatusException.class, () -> cartService.updateCart(cartItem, SecurityContextHolder.getContext().getAuthentication()));
      
  }

  @Test 
  void testCheckoutCartAsNoLoggedIn() {
    assertThrows(NullPointerException.class, () -> ordersService.saveOrder(null));
  }

  @Test 
  void testCheckoutCartAsLoggedIn() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Order order = assertDoesNotThrow(() -> ordersService.saveOrder(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(1, orderRepository.count());
    assertEquals(OrderStatus.FINISHED, order.getStatus());
    assertEquals("c/testaddress", order.getShippingAddress());
    assertEquals("userTest1", order.getUserUsername());
    assertEquals(1, order.getItems().size());
    assertEquals(2, order.getItems().getFirst().getQuantity());
    assertEquals("AMD Ryzen 7 7800X3D", order.getItems().getFirst().getComponentName());
    assertEquals(0, BigDecimal.valueOf(350.00).compareTo(order.getItems().getFirst().getUnitPriceAtPurchase()));
  }

  @Test 
  void testCheckoutCartWithInsufficientStock() {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Cart cart = cartService.getCart(SecurityContextHolder.getContext().getAuthentication());
    CartItem cartItem = cart.getItems().get(0);
    cartItem.setQuantity(10);
    cartService.updateCart(cartItem, SecurityContextHolder.getContext().getAuthentication());

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(0, orderRepository.count());
  }

  @Test 
  void testCheckoutEmptyCart() {
    User user = usersRepository.findByEmail("testadmin1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_ADMIN").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(SecurityContextHolder.getContext().getAuthentication()));
    assertEquals(0, orderRepository.count());
  }

  @Test
  void testCheckoutPublishEvent() throws InterruptedException {
      User newUser = new User("user", "test", "userTestEmail", "c/testAddress",
          "testuserEmail@example.com", null, "REGISTERED_USER");
      usersRepository.save(newUser);

      SecurityContextHolder.getContext().setAuthentication(
          new UsernamePasswordAuthenticationToken(
              org.springframework.security.core.userdetails.User.withUsername(newUser.getId().toString())
                  .password("").authorities("ROLE_REGISTERED_USER").build(),
              null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

      Cart cart = new Cart(newUser);
      newUser.setCart(cart);
      Component component = componentsRepository.findAll().getFirst();
      cart.addItem(new CartItem(cart, component, 1));
      cartRepository.save(cart);

      ordersService.saveOrder(SecurityContextHolder.getContext().getAuthentication());

      long deadline = System.currentTimeMillis() + 3000;
      while (eventRecorder.getEvents().isEmpty() && System.currentTimeMillis() < deadline) {
          Thread.sleep(50);
      }

      assertEquals(1, eventRecorder.getEvents().size());
      assertEquals(EventAction.PURCHASE_COMPLETED, eventRecorder.getEvents().get(0).action());
      assertEquals("user", eventRecorder.getEvents().get(0).name());
      assertEquals("testuserEmail@example.com", eventRecorder.getEvents().get(0).email());
      assertTrue(eventRecorder.getEvents().get(0).purchaseIdString().contains("userTestEmail"));
      assertTrue(eventRecorder.getEvents().get(0).invoiceData().length > 0);
  }

  @Test
  void testInvalidCheckoutDoesNotPublishEvent() throws InterruptedException {
      User user = new User("user", "test", "userTestEmail2", "c/testAddress",
          "testuserEmail2@example.com", null, "REGISTERED_USER");
      usersRepository.save(user);

      SecurityContextHolder.getContext().setAuthentication(
          new UsernamePasswordAuthenticationToken(
              org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                  .password("").authorities("ROLE_REGISTERED_USER").build(),
              null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

      assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(SecurityContextHolder.getContext().getAuthentication()));

      Thread.sleep(300);

      assertTrue(eventRecorder.getEvents().isEmpty());
  }

  @Test 
  void testCheckItemsAvailabilityWithValidStockComponents () {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Cart cart = user.getCart();

    List<CartItem> listCartItems = new ArrayList<>();
    listCartItems.add(new CartItem(cart, componentsRepository.findAll().getFirst(), 1));
    assertDoesNotThrow(() -> ordersService.checkItemsAvailability(listCartItems));
  }

  @Test 
  void testCheckItemsAvailabilityWithInvalidStockComponents () {
    User user = usersRepository.findByEmail("testuser1@example.com").orElseThrow();
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(
            org.springframework.security.core.userdetails.User.withUsername(user.getId().toString())
                .password("").authorities("ROLE_REGISTERED_USER").build(),
            null, List.of(new SimpleGrantedAuthority("ROLE_REGISTERED_USER"))));

    Cart cart = user.getCart();

    List<CartItem> listCartItems = new ArrayList<>();
    listCartItems.add(new CartItem(cart, componentsRepository.findAll().getFirst(), 100));
    List<String> result = ordersService.checkItemsAvailability(listCartItems);

    assertTrue(result.contains("AMD Ryzen 7 7800X3D"));
  }

  @Test 
  void testCheckItemsAvailabilityWithNullItemList () {
    assertThrows(NullPointerException.class, () -> ordersService.checkItemsAvailability(null));
  }

  @Test 
  void testConvertFromCartItemToOrderItem () {
    CartItem cartItem = new CartItem(new Cart(), componentsRepository.findAll().getFirst(), 2);
    cartItem.setId(2L);

    OrderItem orderItem = assertDoesNotThrow(() -> ordersService.convertFromCartItemToOrderItem(cartItem));
    assertEquals(2, orderItem.getQuantity());
    assertEquals("AMD Ryzen 7 7800X3D", orderItem.getComponentName());
    assertEquals(0, BigDecimal.valueOf(350.00).compareTo(orderItem.getUnitPriceAtPurchase()));
  }
}