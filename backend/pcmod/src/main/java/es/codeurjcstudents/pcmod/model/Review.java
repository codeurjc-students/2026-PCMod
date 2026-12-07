package es.codeurjcstudents.pcmod.model;

import java.time.LocalDate;
import java.time.ZoneId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * JPA entity representing a user review and rating for a hardware {@link Component}.
 */
@Entity
public class Review {

  /**
   * Primary key identifier of the review.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id = null;

  /**
   * Short headline of the review (must not be blank).
   */
  @NotBlank(message = "El título de la reseña es obligatorio")
  private String title;

  /**
   * Detailed review text persisted as a {@code TEXT} column (must not be blank).
   */
  @Column(columnDefinition = "TEXT")
  @NotBlank(message = "El contenido de la reseña es obligatorio")
  private String message;

  /**
   * Star rating between 1 and 5 (must not be null).
   */
  @Min(1)
  @Max(5)
  @NotNull(message = "La valoración del producto es obligatoria")
  private Integer rating;

  /**
   * Creation date of the review.
   */
  private LocalDate date;

  /**
   * Author who wrote the review.
   */
  @ManyToOne
  private User user;

  /**
   * Reviewed hardware component.
   */
  @ManyToOne
  private Component component;

  public Review() {
  }

  /**
   * Creates a review with the given fields and sets its creation date to today in {@code Europe/Madrid}.
   *
   * @param title Review title.
   * @param message Review body text.
   * @param rating Score between 1 and 5.
   */
  public Review(String title, String message, Integer rating) {
    super();
    this.title = title;
    this.message = message;
    this.rating = rating;
    this.date = LocalDate.now(ZoneId.of("Europe/Madrid"));
  }

  // Getters and Setters

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public Integer getRating() {
    return rating;
  }

  public void setRating(Integer rating) {
    this.rating = rating;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Component getComponent() {
    return component;
  }

  public void setComponent(Component component) {
    this.component = component;
  }
}