package es.codeurjcstudents.pcmod.service;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.OrdersRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;

@Service
public class OrdersService {
  
  private final OrdersRepository ordersRepository;
  private final OrderMapper orderMapper;
  private final UsersRepository usersRepository;
  private final ComponentsRepository componentsRepository;

  private static final String NOT_FOUND_MESSAGE = "Pedido no encontrado.";
  private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado";
  private static final String COMPONENT_NOT_FOUND = "Componente no encontrado";
  private static final String EMPTY_CART_MESSAGE = "El carro de compra está vacío";

  public OrdersService(OrdersRepository ordersRepository, OrderMapper orderMapper, UsersRepository usersRepository, ComponentsRepository componentsRepository) {
    this.ordersRepository = ordersRepository;
    this.orderMapper = orderMapper;
    this.usersRepository = usersRepository;
    this.componentsRepository = componentsRepository;
  }

  @PreAuthorize("hasRole('ADMIN') or (#user.getId().toString() == principal.username)")
  public Page<Order> getOrdersByUser(User user, Pageable pageable) {
    return ordersRepository.findAllByUser(user, pageable);
  }
  
  @PreAuthorize("hasRole('ADMIN') or @ordersService.isOwner(#orderId, principal.username)")
  public Order getOrder(Long orderId) {
    return ordersRepository.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }

  @PreAuthorize("hasRole('ADMIN')")
  public Page<Order> findAll(Pageable pageable) {
    return ordersRepository.findAll(pageable);
  }

  public boolean isOwner(long orderId, String usernameId) {

    Order order = ordersRepository.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    return order.getUser().getId().equals(Long.valueOf(usernameId));
  }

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

    return ordersRepository.save(order);
  }

  public List<String> checkItemsAvailability(List<CartItem> items) {

    List<String> stockProblems = new ArrayList<>();

    for (CartItem item : items) {
      if (item.getQuantity() > item.getComponent().getStock()) {
        stockProblems.add(item.getComponent().getName());
      }
    }

    return stockProblems;
  }

  public OrderItem convertFromCartItemToOrderItem(CartItem cartItem){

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
