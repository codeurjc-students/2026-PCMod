package es.codeurjcstudents.pcmod.service;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.CartDTO;
import es.codeurjcstudents.pcmod.dto.CartMapper;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.CartRepository;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;

@Service 
public class CartService {

  private final CartRepository cartRepository;
  private final CartMapper cartMapper;
  private final UsersRepository usersRepository;
  private final ComponentsRepository componentsRespository;

  private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado.";
  private static final String COMPONENT_NOT_FOUND_MESSAGE = "Componente no encontrado.";

  public CartService(CartRepository cartRepository, CartMapper cartMapper, UsersRepository usersRepository, ComponentsRepository componentsRespository) {
    this.cartRepository = cartRepository;
    this.cartMapper = cartMapper;
    this.usersRepository = usersRepository;
    this.componentsRespository = componentsRespository;
  }
  
  
  public Cart getCart(Principal principal) {
    
    User user = usersRepository.findById(Long.valueOf(principal.getName())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE));
    return cartRepository.findByUser(user).orElseGet(() -> {
      Cart newCart = new Cart(user);
      return cartRepository.save(newCart);
    });
    
  }

  public Cart clearCart(Principal principal) {
    Cart cart = getCart(principal);
    cart.clear();
    return cartRepository.save(cart);
  }

  public Cart addProduct(Long componentId, Integer quantity, Principal principal) {

    Cart cart = getCart(principal);
    Component component = componentsRespository.findById(componentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));
    
    cart.addItem(new CartItem(cart, component, quantity));

    return cartRepository.save(cart);
  }

  public Cart deleteProduct(Long componentId, Principal principal) {
    
    Cart cart = getCart(principal);
    componentsRespository.findById(componentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));
    
    cart.removeItem(componentId);

    return cartRepository.save(cart);
  }

  public CartDTO toDTO(Cart cart) {
    return cartMapper.toDTO(cart);
  }

  public Cart toDomain(CartDTO cartDTO) {
    return cartMapper.toDomain(cartDTO);
  }

}
