package es.codeurjcstudents.pcmod.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * JPA entity representing a component entry and its quantity inside a {@link Cart}.
 */
@Entity
public class CartItem {

  /**
   * Primary key identifier of the cart item.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * Parent shopping cart (lazily fetched, non-nullable).
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cart_id", nullable = false)
  private Cart cart;

  /**
   * Product component referenced by this item (lazily fetched, non-nullable).
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "component_id", nullable = false)
  private Component component;

  /**
   * Quantity of the component in the cart.
   */
  private int quantity;

  public CartItem() {}

  /**
   * Creates a cart item linking a cart, a component, and a quantity.
   *
   * @param cart Parent shopping cart.
   * @param component Product component added to the cart.
   * @param quantity Initial item quantity.
   */
  public CartItem(Cart cart, Component component, int quantity) {
    this.cart = cart;
    this.component = component;
    this.quantity = quantity;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Cart getCart() {
    return cart;
  }

  public void setCart(Cart cart) {
    this.cart = cart;
  }

  public Component getComponent() {
    return component;
  }

  public void setComponent(Component component) {
    this.component = component;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }
}