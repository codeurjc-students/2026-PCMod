package es.codeurjcstudents.pcmod.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * JPA entity representing a line item within an {@link Order}, preserving historical product name and unit price.
 */
@Entity
public class OrderItem {

  /**
   * Primary key identifier of the order item.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * Parent order containing this item (lazily fetched, non-nullable).
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  /**
   * Referenced catalog component (lazily fetched, nullable, set to null on database-level component deletion).
   */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "component_id", nullable = true)
  @OnDelete(action = OnDeleteAction.SET_NULL)
  private Component component;

  /**
   * Snapshot of the component name so order history stays intact if the component is removed.
   */
  private String componentName;

  /**
   * Ordered quantity of the component.
   */
  private int quantity;

  /**
   * Unit price charged when the order was placed, independent of later catalog price changes.
   */
  private BigDecimal unitPriceAtPurchase;

  public OrderItem() {
  }

  /**
   * Creates an order item and snapshots {@code component.getName()} when a non-null component is supplied.
   *
   * @param order Parent order.
   * @param component Purchased component, or {@code null}.
   * @param quantity Ordered quantity.
   * @param unitPriceAtPurchase Unit price at purchase time.
   */
  public OrderItem(Order order, Component component, int quantity, BigDecimal unitPriceAtPurchase) {
    this.order = order;
    this.component = component;
    this.quantity = quantity;
    this.unitPriceAtPurchase = unitPriceAtPurchase;
    if (component != null) {
      this.componentName = component.getName();
    }
  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Order getOrder() {
    return order;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public Component getComponent() {
    return component;
  }

  public void setComponent(Component component) {
    this.component = component;
  }

  public String getComponentName() {
    return componentName;
  }

  public void setComponentName(String componentName) {
    this.componentName = componentName;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }

  public BigDecimal getUnitPriceAtPurchase() {
    return unitPriceAtPurchase;
  }

  public void setUnitPriceAtPurchase(BigDecimal unitPriceAtPurchase) {
    this.unitPriceAtPurchase = unitPriceAtPurchase;
  }
}