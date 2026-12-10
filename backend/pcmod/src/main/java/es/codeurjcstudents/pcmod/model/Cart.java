package es.codeurjcstudents.pcmod.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

/**
 * JPA entity representing a user's shopping cart.
 */
@Entity
public class Cart {

  /**
   * Primary key identifier of the cart.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * Owner of the shopping cart.
   */
  @OneToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  /**
   * Items contained in the cart. Operations cascade to items and orphaned items are removed on flush/commit.
   */
  @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CartItem> items = new ArrayList<>();

  public Cart() {}

  /**
   * Creates a cart associated with the given user.
   *
   * @param user Cart owner.
   */
  public Cart(User user) {
    this.user = user;
  }

  /**
   * Adds a {@link CartItem} to the cart and synchronizes its back-reference to this cart.
   *
   * @param item Cart item to add.
   */
  public void addItem(CartItem item) {
    items.add(item);
    item.setCart(this);
  }

  /**
   * Removes cart items matching the given component ID.
   *
   * @param componentId Identifier of the component to remove.
   */
  public void removeItem(Long componentId) {
    items.removeIf(item -> item.getComponent().getId().equals(componentId));
  }

  /**
   * Removes all items from the cart.
   */
  public void clear() {
    items.clear();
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
  }

  public List<CartItem> getItems() {
    return items;
  }

  public void setItems(List<CartItem> items) {
    this.items = items;
  }
}