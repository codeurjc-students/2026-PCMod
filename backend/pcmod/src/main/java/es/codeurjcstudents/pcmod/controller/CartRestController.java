package es.codeurjcstudents.pcmod.controller;

import es.codeurjcstudents.pcmod.service.OrdersService;
import java.net.URI;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import es.codeurjcstudents.pcmod.dto.CartDTO;
import es.codeurjcstudents.pcmod.dto.CartItemDTO;
import es.codeurjcstudents.pcmod.dto.OrderDTO;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.service.CartService;

/**
 * REST controller managing shopping cart endpoints under {@code /api/v1/cart},
 * including item retrieval, addition, quantity updates, removal, clearing, and checkout.
 */
@RestController
@RequestMapping("/api/v1/cart")
public class CartRestController {

  /**
   * Service for shopping cart retrieval, modification, and DTO mapping.
   */
  @Autowired
  private CartService cartService;

  /**
   * Service for order creation and DTO mapping during checkout.
   */
  @Autowired
  private OrdersService ordersService;

  /**
   * Retrieves the authenticated user's shopping cart, creating one if none exists yet.
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 200 (OK) and the user's {@link CartDTO}.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         or 404 (Not Found) if the user does not exist.
   */
  @GetMapping("/")
  public ResponseEntity<CartDTO> getCart(Principal principal) {

    Cart cart = cartService.getCart(principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  /**
   * Removes all items from the authenticated user's shopping cart.
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 200 (OK) and the emptied {@link CartDTO}.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         or 404 (Not Found) if the user does not exist.
   */
  @DeleteMapping("/")
  public ResponseEntity<CartDTO> clearCart(Principal principal) {

    Cart cart = cartService.clearCart(principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  /**
   * Adds a component with a positive quantity to the authenticated user's shopping cart.
   *
   * @param componentId Identifier of the component to add.
   * @param quantity Positive quantity to add, passed in the request body.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 200 (OK) and the updated {@link CartDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if the component is already in the cart
   *         or {@code quantity} is less than or equal to zero, 401 (Unauthorized) if the user is not authenticated,
   *         or 404 (Not Found) if the user or component does not exist.
   */
  @PostMapping("/items/{componentId}")
  public ResponseEntity<CartDTO> addProduct(@PathVariable Long componentId, @RequestBody Integer quantity, Principal principal) {

    Cart cart = cartService.addProduct(componentId, quantity, principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  /**
   * Removes a component from the authenticated user's shopping cart.
   *
   * @param componentId Identifier of the component to remove.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 200 (OK) and the updated {@link CartDTO}.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         or 404 (Not Found) if the user or component does not exist.
   */
  @DeleteMapping("/items/{componentId}")
  public ResponseEntity<CartDTO> deleteProduct(@PathVariable Long componentId, Principal principal) {

    Cart cart = cartService.deleteProduct(componentId, principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  /**
   * Updates the quantity of an existing cart item for the authenticated user.
   *
   * @param updatedData Cart item DTO containing item ID, component ID, and new quantity.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 200 (OK) and the updated {@link CartDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if the item is not found in the cart
   *         or the new quantity is less than or equal to zero, 401 (Unauthorized) if the user is not authenticated,
   *         or 404 (Not Found) if the component or user does not exist.
   */
  @PutMapping("/")
  public ResponseEntity<CartDTO> updateCart(@RequestBody CartItemDTO updatedData, Principal principal) {

    CartItem newCartData = cartService.toItemDomain(updatedData);
    Cart updatedCart = cartService.updateCart(newCartData, principal);

    return ResponseEntity.ok(cartService.toDTO(updatedCart));

  }

  /**
   * Creates an order from the authenticated user's shopping cart, clears the cart, and returns status 201 (Created).
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header pointing to {@code /api/v1/orders/{id}},
   *         and the created {@link OrderDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if the cart is empty,
   *         401 (Unauthorized) if the user is not authenticated, 404 (Not Found) if the user or a component does not exist,
   *         or 409 (Conflict) if stock is insufficient.
   */
  @PostMapping("/checkout")
  public ResponseEntity<OrderDTO> checkout(Principal principal) {

    Order order = ordersService.saveOrder(principal);

    cartService.clearCart(principal);

    URI location = fromCurrentContextPath().path("/api/v1/orders/{id}").buildAndExpand(order.getId()).toUri();

    return ResponseEntity.created(location).body(ordersService.toDTO(order));
  }

}
