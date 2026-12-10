package es.codeurjcstudents.pcmod.model;

import es.codeurjcstudents.pcmod.enums.ComponentType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JPA entity representing a PC hardware component available in the catalog.
 */
@Entity
public class Component {

  /**
   * Primary key identifier of the component.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id = null;

  /**
   * Image associated with the component. Removed when the component is deleted or disassociated.
   */
  @OneToOne(cascade = CascadeType.REMOVE, orphanRemoval = true)
  private Image image;

  /**
   * Display name of the component (must not be blank).
   */
  @NotBlank(message = "El nombre del componente es obligatorio")
  private String name;

  /**
   * Detailed description of the component stored as a {@code TEXT} column (must not be blank).
   */
  @Column(columnDefinition = "TEXT")
  @NotBlank(message = "La descripción del componente no puede estar vacía")
  private String description;

  /**
   * Hardware category of the component, persisted as a string enum value.
   */
  @Enumerated(EnumType.STRING)
  @NotNull(message = "El componente debe tener un tipo")
  private ComponentType type;

  /**
   * Manufacturer or brand name of the component.
   */
  @NotBlank(message = "La marca del componente es obligatoria")
  private String brand;

  /**
   * Unit price of the component.
   */
  @NotNull(message = "El precio del componente es obligatorio")
  private BigDecimal price;

  /**
   * Available stock units for the component.
   */
  @NotNull(message = "El stock del componente es obligatorio")
  private Integer stock;

  /**
   * Reviews submitted for this component. Operations cascade and orphaned reviews are removed.
   */
  @OneToMany(mappedBy = "component", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();

  /**
   * Cart items referencing this component. Removed when the component is deleted or disassociated.
   */
  @OneToMany(mappedBy = "component", cascade = CascadeType.REMOVE, orphanRemoval = true)
  private List<CartItem> cartItems = new ArrayList<>();

  public Component() {
  }

  /**
   * Creates a component with its core catalog attributes and an empty review list.
   *
   * @param name Component name.
   * @param description Component description.
   * @param type Component category.
   * @param brand Component brand.
   * @param price Unit price.
   * @param stock Available stock count.
   */
  public Component(String name, String description, ComponentType type, String brand, BigDecimal price, Integer stock) {
    super();
    this.name = name;
    this.description = description;
    this.type = type;
    this.brand = brand;
    this.price = price;
    this.stock = stock;
    this.reviews = new ArrayList<>();
  }

  /**
   * Adds a {@link Review} to the component and sets its back-reference to this component.
   *
   * @param review Review to add.
   */
  public void addReview(Review review) {
    reviews.add(review);
    review.setComponent(this);
  }

  /**
   * Computes the average rating across all reviews of this component, rounded to two decimal places.
   *
   * @return Average rating rounded to two decimals, or {@code 0.0} if there are no reviews.
   */
  public double getAverageRating() {

    if (reviews == null || reviews.isEmpty()) {
      return 0.0;
    }

    double sum = 0.00;
    for (Review review : reviews) {
      sum += review.getRating();
    }

    return Math.round((sum / reviews.size()) * 100.0) / 100.0;

  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Image getImage() {
    return image;
  }

  public void setImage(Image image) {
    this.image = image;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public ComponentType getType() {
    return type;
  }

  public void setType(ComponentType type) {
    this.type = type;
  }

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public Integer getStock() {
    return stock;
  }

  public void setStock(Integer stock) {
    this.stock = stock;
  }

  public List<Review> getReviews() {
    return reviews;
  }

  public void setReviews(List<Review> reviews) {
    this.reviews = reviews;
  }

  public List<CartItem> getCartItems() {
    return cartItems;
  }

  public void setCartItems(List<CartItem> cartItems) {
    this.cartItems = cartItems;
  }
}
