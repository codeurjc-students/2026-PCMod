package es.codeurjcstudents.pcmod.unit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.CartMapper;
import es.codeurjcstudents.pcmod.dto.OrderMapper;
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
import es.codeurjcstudents.pcmod.service.InvoiceService;
import es.codeurjcstudents.pcmod.service.OrdersService;

@Tag("server-unit")
public class CartUnitTests {

  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  @Test
  public void testCartLoadAsNoLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    assertThrows(NullPointerException.class, () -> cartService.getCart(null));
    verify(cartRepository, never()).findByUser(any());
  }

  @Test
  public void testCartLoadWithBadUserId() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> cartService.getCart(principal));
    verify(cartRepository, never()).findByUser(any());
  }

  @Test 
  public void testCartLoadWithNoExistingCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

   User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.empty());

    cartService.getCart(principal);

    verify(cartRepository).findByUser(any());
    verify(cartRepository).save(any());
  }

  @Test 
  public void testCartLoadWithExistingCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));

    Cart cart = cartService.getCart(principal);

    verify(cartRepository).findByUser(any());
    verify(cartRepository, never()).save(any());
    assertEquals(userCart, cart);
  }

  @Test 
  public void testCartClearAsNoLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    assertThrows(NullPointerException.class, () -> cartService.clearCart(null));
    verify(cartRepository, never()).findByUser(any());
  }

  @Test 
  public void testCartClearAsLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));
    when(cartRepository.save(any())).thenReturn(userCart);

    Cart cart = cartService.clearCart(principal);

    verify(cartRepository).findByUser(any());
    verify(cartRepository).save(any());
    assertEquals(0, cart.getItems().size());
  }

  @Test 
  public void testAddProductAsNoLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    assertThrows(NullPointerException.class, () -> cartService.addProduct(1L, 1, null));
    verify(cartRepository, never()).findByUser(any());
  }

  @Test 
  public void testAddProductAsLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));
    when(cartRepository.save(any())).thenReturn(userCart);
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    
    Cart cart = cartService.addProduct(1L, 1, principal);

    verify(cartRepository).findByUser(any());
    verify(cartRepository).save(any());
    assertEquals(1, cart.getItems().size());

  }

  @Test 
  public void testAddInexistentProduct() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(new Cart(user)));
    when(componentsRespository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(1L, 1, principal));
    verify(cartRepository).findByUser(any());
    verify(cartRepository, never()).save(any());
  }

  @Test 
  public void testAddProductWithInvalidQuantity() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));
    when(cartRepository.save(any())).thenReturn(userCart);
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    
    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(1L, -5, principal));

    verify(cartRepository).findByUser(any());
    verify(cartRepository, never()).save(any());

  }

  @Test 
  public void testAddProductThatIsAlreadyInCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);
    component.setId(1L);
    userCart.addItem(new CartItem(userCart, component, 5));

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));
    when(cartRepository.save(any())).thenReturn(userCart);
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    
    assertThrows(ResponseStatusException.class, () -> cartService.addProduct(1L, 5, principal));
    verify(cartRepository).findByUser(any());
    verify(cartRepository, never()).save(any());

  }

  @Test 
  public void testDeleteProductAsNoLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    assertThrows(NullPointerException.class, () -> cartService.deleteProduct(1L, null));
    verify(cartRepository, never()).findByUser(any());
  }

  @Test 
  public void testDeleteProductAsLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart userCart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(userCart));
    when(cartRepository.save(any())).thenReturn(userCart);
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    
    Cart cart = cartService.deleteProduct(1L, principal);

    verify(cartRepository).findByUser(any());
    verify(cartRepository).save(any());
    assertEquals(0, cart.getItems().size());

  }

  @Test 
  public void testDeleteInexistentProduct() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(new Cart(user)));
    when(componentsRespository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResponseStatusException.class, () -> cartService.deleteProduct(1L, principal));
    verify(cartRepository).findByUser(any());
    verify(cartRepository, never()).save(any());
  }

  @Test 
  public void testUpdateCartAsNoLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    assertThrows(NullPointerException.class, () -> cartService.updateCart(new CartItem(), null));
    verify(cartRepository, never()).save(any());
  }

  @Test 
  public void testUpdateCartAsLoggedIn() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart cart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);
    component.setId(1L);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(cart));
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    when(cartRepository.save(any())).thenReturn(cart);

    CartItem cartItem = new CartItem(user.getCart(), component, 5);
    cartItem.setId(1L);

    cart.addItem(cartItem);

    CartItem newCartItemData = new CartItem(user.getCart(), component, 10);
    newCartItemData.setId(1L);

    Cart updatedCart = cartService.updateCart(newCartItemData, principal);
    assertEquals(1, updatedCart.getItems().size());
    assertEquals(10, updatedCart.getItems().get(0).getQuantity());
    verify(cartRepository).save(any());
  }

  
  @Test 
  public void testUpdateInexistentProductInCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart cart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);
    component.setId(1L);
    Component componentEmpty = new Component("sample_empty", "sample_description_empty", ComponentType.CPU, "sample_brand_empty", BigDecimal.valueOf(100.0), 10);
    componentEmpty.setId(2L);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(cart));
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    when(componentsRespository.findById(2L)).thenReturn(Optional.empty());
    when(cartRepository.save(any())).thenReturn(cart);

    CartItem cartItem = new CartItem(user.getCart(), component, 5);
    cartItem.setId(1L);

    cart.addItem(cartItem);

    CartItem newCartItemData = new CartItem(user.getCart(), componentEmpty, 10);
    newCartItemData.setId(1L);

    assertThrows(ResponseStatusException.class, () -> cartService.updateCart(newCartItemData, principal));
    verify(cartRepository, never()).save(any());
  }

  @Test 
  public void testUpdateBadComponentInCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart cart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);
    component.setId(1L);
    Component component2 = new Component("sample_name2", "sample_description2", ComponentType.CPU, "sample_brand2", BigDecimal.valueOf(100.0), 10);
    component2.setId(2L);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(cart));
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    when(cartRepository.save(any())).thenReturn(cart);

    CartItem cartItem = new CartItem(user.getCart(), component, 5);
    cartItem.setId(1L);

    cart.addItem(cartItem);

    CartItem newCartItemData = new CartItem(user.getCart(), component2, 10);
    newCartItemData.setId(1L);

    assertThrows(ResponseStatusException.class, () -> cartService.updateCart(newCartItemData, principal));
    verify(cartRepository, never()).save(any());
  }

  @Test 
  public void testUpdateBadQuantityInCart() {
    CartRepository cartRepository = mock(CartRepository.class);
    CartMapper cartMapper = mock(CartMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRespository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    CartService cartService = new CartService(cartRepository, cartMapper, usersRepository, componentsRespository);

    User user = new User("user", "test", "userTest", "c/testaddress", "testuser@example.com",
        passwordEncoder.encode("pass"), "REGISTERED_USER");
    Cart cart = new Cart(user);
    Component component = new Component("sample_name", "sample_description", ComponentType.CPU, "sample_brand", BigDecimal.valueOf(100.0), 10);
    component.setId(1L);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cartRepository.findByUser(any())).thenReturn(Optional.of(cart));
    when(componentsRespository.findById(1L)).thenReturn(Optional.of(component));
    when(cartRepository.save(any())).thenReturn(cart);

    CartItem cartItem = new CartItem(user.getCart(), component, 5);
    cartItem.setId(1L);

    cart.addItem(cartItem);

    CartItem newCartItemData = new CartItem(user.getCart(), component, -10);
    newCartItemData.setId(1L);

    assertThrows(ResponseStatusException.class, () -> cartService.updateCart(newCartItemData, principal));
    verify(cartRepository, never()).save(any());

  }

  @Test
  public void testCheckoutCartAsNoLoggedIn() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    assertThrows(NullPointerException.class, () -> ordersService.saveOrder(null));

    verify(ordersRepository, never()).save(any());
    verify(usersRepository, never()).findById(any());
    verify(componentsRepository, never()).findByIdWithLock(anyLong());
  }

  @Test
  public void testCheckoutCartAsLoggedIn() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("user1", "test", "userTest1", "c/testaddress",
        "testuser1@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);
    component.setId(1L);

    Cart cart = new Cart(user);
    user.setCart(cart);
    cart.addItem(new CartItem(cart, component, 2));

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(componentsRepository.findByIdWithLock(1L)).thenReturn(Optional.of(component));
    when(ordersRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Order order = assertDoesNotThrow(() -> ordersService.saveOrder(principal));

    assertEquals("userTest1", order.getUserUsername());
    assertEquals(0, BigDecimal.valueOf(700.00).compareTo(order.getTotalPrice()));
    assertEquals("c/testaddress", order.getShippingAddress());
    assertEquals(OrderStatus.FINISHED, order.getStatus());
    assertEquals(1, order.getItems().size());
    assertEquals("AMD Ryzen 7 7800X3D", order.getItems().get(0).getComponentName());
    assertEquals(2, order.getItems().get(0).getQuantity());
    assertEquals(0, BigDecimal.valueOf(350.00).compareTo(order.getItems().get(0).getUnitPriceAtPurchase()));
    assertEquals(3, component.getStock());

    verify(usersRepository).findById(1L);
    verify(ordersRepository).save(any(Order.class));
    verify(componentsRepository).findByIdWithLock(1L);
  }

  @Test
  public void testCheckoutCartWithInsufficientStock() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("user1", "test", "userTest1", "c/testaddress",
        "testuser1@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);
    component.setId(1L);

    Cart cart = new Cart(user);
    user.setCart(cart);
    cart.addItem(new CartItem(cart, component, 10));

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(componentsRepository.findByIdWithLock(1L)).thenReturn(Optional.of(component));

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(principal));

    verify(usersRepository).findById(1L);
    verify(componentsRepository).findByIdWithLock(1L);
    verify(ordersRepository, never()).save(any());
    assertEquals(5, component.getStock());
  }

  @Test
  public void testCheckoutEmptyCart() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("admin", "test", "adminTest1", "c/testaddress",
        "testadmin1@example.com", passwordEncoder.encode("adminpass"), "REGISTERED_USER");

    Cart cart = new Cart(user);
    user.setCart(cart);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(principal));

    verify(usersRepository).findById(1L);
    verify(ordersRepository, never()).save(any());
    verify(componentsRepository, never()).findByIdWithLock(anyLong());
  }

  @Test
  public void testCheckoutNullCart() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    Principal principal = mock(Principal.class);

    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("admin", "test", "adminTest1", "c/testaddress",
        "testadmin1@example.com", passwordEncoder.encode("adminpass"), "REGISTERED_USER");

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(principal));

    verify(usersRepository).findById(1L);
    verify(ordersRepository, never()).save(any());
    verify(componentsRepository, never()).findByIdWithLock(anyLong());
  }

  @Test
  public void testCheckoutPublishEvent() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("userTestEmail", "test", "userTestEmail", "c/testaddress",
        "testuserEmail@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);
    component.setId(1L);

    Cart cart = new Cart(user);
    user.setCart(cart);
    cart.addItem(new CartItem(cart, component, 2));

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));
    when(componentsRepository.findByIdWithLock(1L)).thenReturn(Optional.of(component));
    when(ordersRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    byte[] expected = {1, 2, 3};
    when(invoiceService.generateInvoice(any(), anyString())).thenReturn(expected);

    ordersService.saveOrder(principal);

    ArgumentCaptor<PurchaseCompletedEvent> eventCaptor = ArgumentCaptor.forClass(PurchaseCompletedEvent.class);
    verify(eventPublisher).publishEvent(eventCaptor.capture());

    PurchaseCompletedEvent publishedEvent = eventCaptor.getValue();
    assertEquals(EventAction.PURCHASE_COMPLETED, publishedEvent.action());
    assertEquals("userTestEmail", publishedEvent.name());
    assertEquals("testuserEmail@example.com", publishedEvent.email());
    assertTrue(publishedEvent.purchaseIdString().contains("userTestEmail"));
    assertArrayEquals(expected, publishedEvent.invoiceData());
  }

  @Test
  public void testInvalidCheckoutDoesNotPublishEvent() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    Principal principal = mock(Principal.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("userTestEmail", "test", "userTestEmail", "c/testaddress",
        "testuserEmail@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Cart cart = new Cart(user);
    user.setCart(cart);

    when(principal.getName()).thenReturn("1");
    when(usersRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThrows(ResponseStatusException.class, () -> ordersService.saveOrder(principal));

    verify(eventPublisher, never()).publishEvent(any());
  }

  @Test
  public void testCheckItemsAvailabilityWithValidStockComponents() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("user1", "test", "userTest1", "c/testaddress",
        "testuser1@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Cart cart = new Cart(user);

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);

    List<CartItem> cartItems = new ArrayList<>();
    cartItems.add(new CartItem(cart, component, 1));

    List<String> result = assertDoesNotThrow(() -> ordersService.checkItemsAvailability(cartItems));

    assertTrue(result.isEmpty());
  }

  @Test
  public void testCheckItemsAvailabilityWithInvalidStockComponents() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    User user = new User("user1", "test", "userTest1", "c/testaddress",
        "testuser1@example.com", passwordEncoder.encode("pass"), "REGISTERED_USER");

    Cart cart = new Cart(user);

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);

    List<CartItem> cartItems = new ArrayList<>();
    cartItems.add(new CartItem(cart, component, 100));

    List<String> result = ordersService.checkItemsAvailability(cartItems);

    assertTrue(result.contains("AMD Ryzen 7 7800X3D"));
  }

  @Test
  public void testCheckItemsAvailabilityWithNullItemsList() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    assertThrows(NullPointerException.class, () -> ordersService.checkItemsAvailability(null));
  }

  @Test
  public void testConvertFromCartItemToOrderItem() {
    OrdersRepository ordersRepository = mock(OrdersRepository.class);
    OrderMapper orderMapper = mock(OrderMapper.class);
    UsersRepository usersRepository = mock(UsersRepository.class);
    ComponentsRepository componentsRepository = mock(ComponentsRepository.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvoiceService invoiceService = mock(InvoiceService.class);
    OrdersService ordersService = new OrdersService(ordersRepository, orderMapper, usersRepository, componentsRepository, eventPublisher, invoiceService);

    Component component = new Component("AMD Ryzen 7 7800X3D", "8 núcleos y 16 hilos ideales para gaming",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);

    CartItem cartItem = new CartItem(new Cart(), component, 2);
    cartItem.setId(2L);

    OrderItem orderItem = assertDoesNotThrow(() -> ordersService.convertFromCartItemToOrderItem(cartItem));

    assertEquals("AMD Ryzen 7 7800X3D", orderItem.getComponentName());
    assertEquals(2, orderItem.getQuantity());
    assertEquals(0, BigDecimal.valueOf(350.00).compareTo(orderItem.getUnitPriceAtPurchase()));
  }
}
