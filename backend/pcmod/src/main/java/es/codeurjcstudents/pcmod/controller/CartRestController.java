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

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import es.codeurjcstudents.pcmod.dto.CartDTO;
import es.codeurjcstudents.pcmod.dto.CartItemDTO;
import es.codeurjcstudents.pcmod.dto.OrderDTO;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.service.CartService;

@RestController
@RequestMapping("/api/v1/cart")
public class CartRestController {

  @Autowired
  private CartService cartService;

  @Autowired 
  private OrdersService ordersService;

  @GetMapping("/")
  public ResponseEntity<CartDTO> getCart(Principal principal) {

    Cart cart = cartService.getCart(principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  @DeleteMapping("/")
  public ResponseEntity<CartDTO> clearCart(Principal principal) {

    Cart cart = cartService.clearCart(principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  @PostMapping("/items/{componentId}")
  public ResponseEntity<CartDTO> addProduct(@PathVariable Long componentId, @RequestBody Integer quantity, Principal principal) {

    Cart cart = cartService.addProduct(componentId, quantity,principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  @DeleteMapping("/items/{componentId}")
  public ResponseEntity<CartDTO> deleteProduct(@PathVariable Long componentId, Principal principal) {

    Cart cart = cartService.deleteProduct(componentId, principal);

    return ResponseEntity.ok(cartService.toDTO(cart));
  }

  @PutMapping("/")
  public ResponseEntity<CartDTO> updateCart(@RequestBody CartItemDTO updatedData, Principal principal) {

    CartItem newCartData = cartService.toItemDomain(updatedData);
    Cart updatedCart = cartService.updateCart(newCartData, principal);

    return ResponseEntity.ok(cartService.toDTO(updatedCart));

  }

  @PostMapping("/checkout")
  public ResponseEntity<OrderDTO> checkout(Principal principal){

    Order order = ordersService.saveOrder(principal);

    cartService.clearCart(principal);

    URI location = fromCurrentContextPath().path("/api/v1/orders/{id}").buildAndExpand(order.getId()).toUri();

    return ResponseEntity.created(location).body(ordersService.toDTO(order));
  }

}
