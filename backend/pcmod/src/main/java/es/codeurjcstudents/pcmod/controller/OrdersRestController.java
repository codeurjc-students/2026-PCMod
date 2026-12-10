package es.codeurjcstudents.pcmod.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.OrderDTO;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.service.OrdersService;
import es.codeurjcstudents.pcmod.service.UsersService;

/**
 * REST controller exposing order query endpoints under {@code /api/v1/orders}
 * for user order history, individual order lookup, and admin-wide order listings.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrdersRestController {

  /**
   * Service for retrieving orders, checking ownership, and mapping order DTOs.
   */
  @Autowired
  private OrdersService ordersService;

  /**
   * Service for resolving user entities.
   */
  @Autowired
  private UsersService usersService;

  /**
   * Retrieves a paginated list of orders belonging to the authenticated user.
   *
   * @param pageable Pagination and sorting parameters.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link Page} of {@link OrderDTO} objects for the user.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the principal ID.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  @GetMapping("/")
  public Page<OrderDTO> getOrdersByUser(Pageable pageable, Principal principal) {
    User user = usersService.getUser(Long.valueOf(principal.getName()));
    return ordersService.getOrdersByUser(user, pageable).map(order -> ordersService.toDTO(order));
  }

  /**
   * Retrieves a single order by ID if the caller is an administrator or the order owner.
   *
   * @param id Identifier of the order.
   * @return {@link ResponseEntity} with status 200 (OK) and the requested {@link OrderDTO}.
   * @throws ResponseStatusException with status 404 (Not Found) if no order exists with {@code id}.
   */
  @GetMapping("/{id}")
  public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
    Order order = ordersService.getOrder(id);
    return ResponseEntity.ok(ordersService.toDTO(order));
  }

  /**
   * Retrieves a paginated list of all orders in the system. Requires the {@code ADMIN} role.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of all {@link OrderDTO} objects.
   */
  @GetMapping("/all")
  public Page<OrderDTO> getAllOrders(Pageable pageable) {
    return ordersService.findAll(pageable).map(order -> ordersService.toDTO(order));
  }
}