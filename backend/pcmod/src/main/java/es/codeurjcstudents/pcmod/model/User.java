package es.codeurjcstudents.pcmod.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

/**
 * JPA entity representing an application user persisted in {@code UserTable} to avoid SQL reserved keyword conflicts.
 */
@Entity(name = "UserTable")
public class User {

  /**
   * Primary key identifier of the user.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * First name of the user.
   */
  private String name;

  /**
   * Last name or surname of the user.
   */
  private String surname;

  /**
   * Unique username of the user.
   */
  private String username;

  /**
   * Unique email address of the user.
   */
  private String email;

  /**
   * Encoded password hash of the user.
   */
  private String encodedPassword;

  /**
   * Default postal or shipping address of the user.
   */
  private String address;

  /**
   * Profile image associated with the user; operations cascade to the image.
   */
  @OneToOne(cascade = CascadeType.ALL)
  private Image image;

  /**
   * Security roles assigned to the user, stored in a separate collection table and fetched eagerly.
   */
  @ElementCollection(fetch = FetchType.EAGER)
  private List<String> roles;

  /**
   * Reviews written by the user. Operations cascade and orphaned reviews are removed on flush/commit.
   */
  @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Review> reviews = new ArrayList<>();

  /**
   * Shopping cart owned by the user. Operations cascade and an orphaned cart is removed on flush/commit.
   */
  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
  private Cart cart;

  /**
   * Orders placed by the user, mapped by the {@code user} field in {@link Order}.
   */
  @OneToMany(mappedBy = "user")
  private List<Order> orders = new ArrayList<>();

  public User() {
  }

  /**
   * Creates a user with profile data, an immutable role list, and empty review and order collections.
   *
   * @param name User first name.
   * @param surname User last name.
   * @param username User login name.
   * @param address User address.
   * @param email User email address.
   * @param encodedPassword Encoded password string.
   * @param roles Role identifiers assigned to the user.
   */
  public User(String name, String surname, String username, String address, String email, String encodedPassword,
      String... roles) {
    this.name = name;
    this.surname = surname;
    this.username = username;
    this.address = address;
    this.email = email;
    this.encodedPassword = encodedPassword;
    this.reviews = new ArrayList<>();
    this.orders = new ArrayList<>();
    this.roles = List.of(roles);
  }

  /**
   * Adds a {@link Review} to the user's list and sets its back-reference to this user.
   *
   * @param review Review to add.
   */
  public void addReview(Review review) {
    reviews.add(review);
    review.setUser(this);
  }

  /**
   * Adds an {@link Order} to the user's list and sets its back-reference to this user.
   *
   * @param order Order to add.
   */
  public void addOrder(Order order) {
    orders.add(order);
    order.setUser(this);
  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getSurname() {
    return surname;
  }

  public void setSurname(String surname) {
    this.surname = surname;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getEncodedPassword() {
    return encodedPassword;
  }

  public void setEncodedPassword(String encodedPassword) {
    this.encodedPassword = encodedPassword;
  }

  public Image getImage() {
    return image;
  }

  public void setImage(Image image) {
    this.image = image;
  }

  public List<String> getRoles() {
    return roles;
  }

  public void setRoles(List<String> roles) {
    this.roles = roles;
  }

  public List<Review> getReviews() {
    return reviews;
  }

  public void setReviews(List<Review> reviews) {
    this.reviews = reviews;
  }

  public Cart getCart() {
    return cart;
  }

  public void setCart(Cart cart) {
    this.cart = cart;
  }

  public List<Order> getOrders() {
    return orders;
  }

  public void setOrders(List<Order> orders) {
    this.orders = orders;
  }
}