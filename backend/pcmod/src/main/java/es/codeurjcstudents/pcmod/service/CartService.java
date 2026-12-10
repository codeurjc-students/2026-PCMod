package es.codeurjcstudents.pcmod.service;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.CartDTO;
import es.codeurjcstudents.pcmod.dto.CartItemDTO;
import es.codeurjcstudents.pcmod.dto.CartMapper;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.CartRepository;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;

/**
 * Service layer for managing shopping {@link Cart} entities, cart items, and DTO conversions.
 */
@Service
public class CartService {

  private final CartRepository cartRepository;
  private final CartMapper cartMapper;
  private final UsersRepository usersRepository;
  private final ComponentsRepository componentsRespository;

  private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado.";
  private static final String COMPONENT_NOT_FOUND_MESSAGE = "Componente no encontrado.";
  private static final String INVALID_QUANTITY_MESSAGE = "Cantidad inválida. Debe ser mayor que cero.";
  private static final String BAD_COMPONENT_UPDATE_MESSAGE = "No se ha encontrado el elemento con los datos recibidos.";

  public CartService(CartRepository cartRepository, CartMapper cartMapper, UsersRepository usersRepository, ComponentsRepository componentsRespository) {
    this.cartRepository = cartRepository;
    this.cartMapper = cartMapper;
    this.usersRepository = usersRepository;
    this.componentsRespository = componentsRespository;
  }

  /**
   * Retrieves the shopping cart for the authenticated user, creating and saving a new one if none exists yet.
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Existing or newly created {@link Cart} for the user.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the given ID.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  public Cart getCart(Principal principal) {

    User user = usersRepository.findById(Long.valueOf(principal.getName())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE));
    return cartRepository.findByUser(user).orElseGet(() -> {
      Cart newCart = new Cart(user);
      return cartRepository.save(newCart);
    });

  }

  /**
   * Removes all items from the authenticated user's shopping cart and persists the change.
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Cleared and saved {@link Cart}.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the given ID.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  public Cart clearCart(Principal principal) {
    Cart cart = getCart(principal);
    cart.clear();
    return cartRepository.save(cart);
  }

  /**
   * Adds a component with a positive quantity to the authenticated user's cart if it is not already present.
   *
   * @param componentId Identifier of the component to add.
   * @param quantity Positive quantity to add (must be greater than zero).
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Updated and saved {@link Cart}.
   * @throws ResponseStatusException with status 400 (Bad Request) if the component is already in the cart
   *         or {@code quantity} is less than or equal to zero, or 404 (Not Found) if the user or component does not exist.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  public Cart addProduct(Long componentId, Integer quantity, Principal principal) {

    Cart cart = getCart(principal);
    Component component = componentsRespository.findById(componentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));

    if (cart.getItems().stream().anyMatch(item -> item.getComponent().getId().equals(componentId))) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El componente ya está en el carro de compra.");
    }

    if (quantity <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_QUANTITY_MESSAGE);
    }

    cart.addItem(new CartItem(cart, component, quantity));

    return cartRepository.save(cart);
  }

  /**
   * Removes a component from the authenticated user's shopping cart and persists the change.
   *
   * @param componentId Identifier of the component to remove from the cart.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Updated and saved {@link Cart}.
   * @throws ResponseStatusException with status 404 (Not Found) if the user or component does not exist.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  public Cart deleteProduct(Long componentId, Principal principal) {

    Cart cart = getCart(principal);
    componentsRespository.findById(componentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));

    cart.removeItem(componentId);

    return cartRepository.save(cart);
  }

  /**
   * Updates the quantity of an existing item in the authenticated user's cart after verifying item identity
   * and a positive quantity.
   *
   * @param newCartItemData Cart item payload containing item ID, component reference, and new quantity.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Updated and saved {@link Cart}.
   * @throws ResponseStatusException with status 400 (Bad Request) if no matching item exists in the cart
   *         or the new quantity is less than or equal to zero, or 404 (Not Found) if the component or user does not exist.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  public Cart updateCart(CartItem newCartItemData, Principal principal) {

    componentsRespository.findById(newCartItemData.getComponent().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));

    Cart cart = getCart(principal);

    CartItem cartItem = cart.getItems().stream()
        .filter(item ->
            item.getId().equals(newCartItemData.getId()) &&
            item.getComponent().getId().equals(newCartItemData.getComponent().getId())
        )
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.BAD_REQUEST, BAD_COMPONENT_UPDATE_MESSAGE));

    if (newCartItemData.getQuantity() <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_QUANTITY_MESSAGE);
    }

    cartItem.setQuantity(newCartItemData.getQuantity());

    return cartRepository.save(cart);

  }

  public CartDTO toDTO(Cart cart) {
    return cartMapper.toDTO(cart);
  }

  public Cart toDomain(CartDTO cartDTO) {
    return cartMapper.toDomain(cartDTO);
  }

  public CartItem toItemDomain(CartItemDTO cartItemDTO) {
    return cartMapper.toItemDomain(cartItemDTO);
  }

}
