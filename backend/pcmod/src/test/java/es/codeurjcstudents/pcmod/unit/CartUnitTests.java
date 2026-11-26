package es.codeurjcstudents.pcmod.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.CartMapper;
import es.codeurjcstudents.pcmod.enums.ComponentType;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.CartRepository;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;
import es.codeurjcstudents.pcmod.service.CartService;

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
}
