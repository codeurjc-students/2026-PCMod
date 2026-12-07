package es.codeurjcstudents.pcmod.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import es.codeurjcstudents.pcmod.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

/**
 * JPA entity representing a customer order persisted in {@code OrderTable} to avoid SQL reserved keyword conflicts.
 */
@Entity(name = "OrderTable")
public class Order {

  /**
   * Primary key identifier of the order.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * User who placed the order (lazily fetched, nullable, set to null on database-level user deletion).
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private User user;

  /**
   * Snapshot of the buyer's username so order history remains readable if the user is deleted.
   */
  private String userUsername;

  /**
   * Lifecycle state of the order persisted as a string enum value.
   */
  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  /**
   * Total monetary amount of the order.
   */
  private BigDecimal totalPrice;

  /**
   * Delivery address for the order.
   */
  private String shippingAddress;

  /**
   * Creation timestamp in the {@code Europe/Madrid} time zone.
   */
  private LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Europe/Madrid"));

  /**
   * Line items belonging to this order. Operations cascade and orphaned items are removed on flush/commit.
   */
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();

  public Order() {
  }

  /**
   * Creates an order and snapshots the user's username when a non-null user is provided.
   *
   * @param user Customer placing the order, or {@code null}.
   * @param status Initial order status.
   * @param shippingAddress Shipping destination address.
   * @param createdAt Order creation timestamp.
   */
  public Order(User user, OrderStatus status, String shippingAddress, LocalDateTime createdAt) {
    this.user = user;
    if (user != null) {
      this.userUsername = user.getUsername();
    }
    this.status = status;
    this.shippingAddress = shippingAddress;
    this.createdAt = createdAt;
  }

  /**
   * Adds an {@link OrderItem} to the order and sets its back-reference to this order.
   *
   * @param item Order item to add.
   */
  public void addItem(OrderItem item) {
    items.add(item);
    item.setOrder(this);
  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
    if (user != null) {
      this.userUsername = user.getUsername();
    }
  }

  public String getUserUsername() {
    return userUsername;
  }

  public void setUserUsername(String userUsername) {
    this.userUsername = userUsername;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }

  public BigDecimal getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(BigDecimal totalPrice) {
    this.totalPrice = totalPrice;
  }

  public String getShippingAddress() {
    return shippingAddress;
  }

  public void setShippingAddress(String shippingAddress) {
    this.shippingAddress = shippingAddress;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public List<OrderItem> getItems() {
    return items;
  }

  public void setItems(List<OrderItem> items) {
    this.items = items;
  }
}