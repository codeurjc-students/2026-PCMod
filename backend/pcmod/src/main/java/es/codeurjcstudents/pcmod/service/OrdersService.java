package es.codeurjcstudents.pcmod.service;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.OrderDTO;
import es.codeurjcstudents.pcmod.dto.OrderMapper;
import es.codeurjcstudents.pcmod.enums.OrderStatus;
import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.PurchaseCompletedEvent;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.OrdersRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;

/**
 * Service layer for querying, validating, and creating {@link Order} entities from a user's shopping cart.
 */
@Service
public class OrdersService {

  private final OrdersRepository ordersRepository;
  private final OrderMapper orderMapper;
  private final UsersRepository usersRepository;
  private final ComponentsRepository componentsRepository;
  private final ApplicationEventPublisher eventPublisher;
	private final InvoiceService invoiceService;

  private static final String NOT_FOUND_MESSAGE = "Pedido no encontrado.";
  private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado";
  private static final String COMPONENT_NOT_FOUND = "Componente no encontrado";
  private static final String EMPTY_CART_MESSAGE = "El carro de compra está vacío";

  public OrdersService(OrdersRepository ordersRepository, OrderMapper orderMapper, UsersRepository usersRepository, 
      ComponentsRepository componentsRepository, ApplicationEventPublisher eventPublisher, InvoiceService invoiceService) {
    this.ordersRepository = ordersRepository;
    this.orderMapper = orderMapper;
    this.usersRepository = usersRepository;
    this.componentsRepository = componentsRepository;
    this.eventPublisher = eventPublisher;
    this.invoiceService = invoiceService;
  }

  /**
   * Retrieves a paginated list of orders placed by a given user.
   * Accessible to users with the {@code ADMIN} role or matching the target {@code user} ID.
   *
   * @param user Owner of the orders to retrieve.
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link Order} entities for the user.
   */
  @PreAuthorize("hasRole('ADMIN') or (#user.getId().toString() == principal.username)")
  public Page<Order> getOrdersByUser(User user, Pageable pageable) {
    return ordersRepository.findAllByUser(user, pageable);
  }

  /**
   * Retrieves a single order by ID.
   * Accessible to users with the {@code ADMIN} role or matching {@link #isOwner(long, String)}.
   *
   * @param orderId Identifier of the order.
   * @return Found {@link Order} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if no order exists with the given ID.
   */
  @PreAuthorize("hasRole('ADMIN') or @ordersService.isOwner(#orderId, principal.username)")
  public Order getOrder(Long orderId) {
    return ordersRepository.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }

  /**
   * Retrieves a paginated list of all orders in the system. Requires the {@code ADMIN} role.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of all {@link Order} entities.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public Page<Order> findAll(Pageable pageable) {
    return ordersRepository.findAll(pageable);
  }

  /**
   * Checks whether the given principal username (expected to be a numeric user ID) owns the specified order.
   *
   * @param orderId Identifier of the order to check.
   * @param usernameId Authenticated principal name representing the user ID.
   * @return {@code true} if the order belongs to the user, {@code false} otherwise.
   * @throws ResponseStatusException with status 404 (Not Found) if no order exists with {@code orderId}.
   * @throws NumberFormatException if {@code usernameId} cannot be parsed as a {@code Long}.
   */
  public boolean isOwner(long orderId, String usernameId) {

    Order order = ordersRepository.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    return order.getUser().getId().equals(Long.valueOf(usernameId));
  }

  /**
   * Creates and persists an order from the authenticated user's cart, locking cart components by ID,
   * verifying stock availability, decrementing component stock, and marking the order as {@code FINISHED}.
   *
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return Saved {@link Order} entity.
   * @throws ResponseStatusException with status 400 (Bad Request) if the cart is null or empty,
   *         404 (Not Found) if the user or a referenced component does not exist, or
   *         409 (Conflict) if one or more cart items exceed available stock.
   * @throws NumberFormatException if {@code principal.getName()} is not a valid {@code Long}.
   */
  @Transactional
  public Order saveOrder(Principal principal) {

    User user = usersRepository.findById(Long.valueOf(principal.getName())).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE));
    Cart cart = user.getCart();

    if (cart == null || cart.getItems().isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, EMPTY_CART_MESSAGE);
    }

    List<CartItem> cartItems = cart.getItems().stream().sorted(Comparator.comparing(item -> item.getComponent().getId())).toList();

    for (CartItem item : cartItems) {
      Component component = componentsRepository.findByIdWithLock(item.getComponent().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND));
      item.setComponent(component);
    }

    List<String> stockProblems = checkItemsAvailability(cartItems);

    if (!stockProblems.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay stock suficiente de los siguientes productos:\n• " + String.join("\n• ", stockProblems));
    }

    Order order = new Order();
    order.setStatus(OrderStatus.PENDING);
    BigDecimal totalPrice = BigDecimal.ZERO;

    for (CartItem item : cartItems) {
      OrderItem orderItem = convertFromCartItemToOrderItem(item);
      order.addItem(orderItem);
      totalPrice = totalPrice.add(orderItem.getUnitPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())));

      Component component = item.getComponent();
      component.setStock(component.getStock() - item.getQuantity());
    }

    order.setUser(user);
    order.setUserUsername(user.getUsername());
    order.setTotalPrice(totalPrice);
    order.setShippingAddress(user.getAddress());
    order.setCreatedAt(LocalDateTime.now(ZoneId.of("Europe/Madrid")));
    order.setStatus(OrderStatus.FINISHED);

    Order savedOrder = ordersRepository.save(order);

    String formattedDate = savedOrder.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy-HH:mm"));
    String purchaseIdString = "#" + savedOrder.getId() + "-" + formattedDate + "-" + savedOrder.getUserUsername();

    byte[] invoiceData = invoiceService.generateInvoice(savedOrder, purchaseIdString);

    PurchaseCompletedEvent purchaseEvent = new PurchaseCompletedEvent(EventAction.PURCHASE_COMPLETED, user.getName(), user.getEmail(), purchaseIdString, invoiceData);
    eventPublisher.publishEvent(purchaseEvent);

    return savedOrder;
  }

  /**
   * Checks whether each cart item's requested quantity fits within the component's current stock.
   *
   * @param items Cart items to verify against component stock.
   * @return List of component names with insufficient stock, or an empty list if all items are available.
   */
  public List<String> checkItemsAvailability(List<CartItem> items) {

    List<String> stockProblems = new ArrayList<>();

    for (CartItem item : items) {
      if (item.getQuantity() > item.getComponent().getStock()) {
        stockProblems.add(item.getComponent().getName());
      }
    }

    return stockProblems;
  }

  /**
   * Builds an {@link OrderItem} from a {@link CartItem}, capturing the component's current name and unit price.
   *
   * @param cartItem Source cart item.
   * @return Constructed {@link OrderItem} entity (not yet persisted).
   */
  public OrderItem convertFromCartItemToOrderItem(CartItem cartItem) {

    OrderItem orderItem = new OrderItem();

    orderItem.setComponent(cartItem.getComponent());
    orderItem.setComponentName(cartItem.getComponent().getName());
    orderItem.setQuantity(cartItem.getQuantity());
    orderItem.setUnitPriceAtPurchase(cartItem.getComponent().getPrice());

    return orderItem;

  }

  public OrderDTO toDTO(Order order) {
    return orderMapper.toDTO(order);
  }

  public Order toDomain(OrderDTO orderDTO) {
    return orderMapper.toDomain(orderDTO);
  }
}
