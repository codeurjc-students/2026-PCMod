package es.codeurjcstudents.pcmod.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.ReviewDTO;
import es.codeurjcstudents.pcmod.dto.ReviewMapper;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Review;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.ReviewsRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;
import jakarta.transaction.Transactional;

/**
 * Service layer for managing {@link Review} entities, validation rules, ownership checks, and DTO mappings.
 */
@Service
public class ReviewsService {

  private final ReviewsRepository reviewRepository;
  private final ReviewMapper reviewMapper;
  private final ComponentsRepository componentRepository;
  private final UsersRepository userRepository;

  private static final String NOT_FOUND_MESSAGE = "Reseña no encontrada.";
  private static final String COMPONENT_NOT_FOUND_MESSAGE = "Componente no encontrado.";
  private static final String USER_NOT_FOUND_MESSAGE = "Usuario no encontrado.";

  public ReviewsService(ReviewsRepository reviewsRepository, ReviewMapper reviewMapper, ComponentsRepository componentRepository,
      UsersRepository userRepository) {
    this.reviewRepository = reviewsRepository;
    this.reviewMapper = reviewMapper;
    this.componentRepository = componentRepository;
    this.userRepository = userRepository;
  }

  /**
   * Associates and persists a {@link Review} for a user and component without duplicate or validation checks;
   * intended only for sample data seeding.
   *
   * @param userId Identifier of the review author.
   * @param componentId Identifier of the reviewed component.
   * @param review Review entity to persist.
   * @return Saved {@link Review} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if the user or component does not exist.
   */
  @Transactional
  public Review createReview(Long userId, Long componentId, Review review) {

    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE));

    Component component = componentRepository.findById(componentId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));

    user.addReview(review);
    component.addReview(review);

    return reviewRepository.save(review);
  }

  /**
   * Retrieves a paginated list of reviews belonging to a given component.
   *
   * @param id Identifier of the component.
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link Review} entities for the component.
   */
  public Page<Review> findAllByComponent(long id, Pageable pageable) {
    return reviewRepository.findAllByComponentId(id, pageable);
  }

  /**
   * Validates and persists a new review for the authenticated user on a component, setting the date to today
   * in {@code Europe/Madrid}. Requires {@code REGISTERED_USER} role and matching {@code userId}.
   *
   * @param review Review entity to validate and save.
   * @param userId Identifier of the user creating the review.
   * @param componentId Identifier of the component being reviewed.
   * @return Saved {@link Review} entity.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the user lacks the {@code REGISTERED_USER} role or {@code userId} does not match the principal,
   *         404 (Not Found) if the user or component does not exist, or
   *         409 (Conflict) if the user has already reviewed this component.
   */
  @PreAuthorize("hasRole('REGISTERED_USER') and (#userId.toString() == principal.username)")
  @Transactional
  public Review save(Review review, long userId, long componentId) {

    if (reviewRepository.existsByComponentIdAndUserId(componentId, userId)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Validación fallida:\n• Ya existe una reseña de este producto para tu usuario.");
    }

    List<String> errors = validateReview(review);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE));

    Component component = componentRepository.findById(componentId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, COMPONENT_NOT_FOUND_MESSAGE));

    review.setDate(LocalDate.now(ZoneId.of("Europe/Madrid")));
    user.addReview(review);
    component.addReview(review);

    return reviewRepository.save(review);
  }

  /**
   * Deletes a review if it belongs to the given component.
   * Accessible to users with the {@code ADMIN} role or matching {@link #isOwner(long, String)}.
   *
   * @param componentId Expected component identifier of the review.
   * @param reviewId Identifier of the review to delete.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the user is neither an administrator nor the review owner, or
   *         404 (Not Found) if the review does not exist.
   * @throws NoSuchElementException if the review does not belong to {@code componentId}.
   */
  @PreAuthorize("hasRole('ADMIN') or @reviewsService.isOwner(#reviewId, principal.username)")
  public void delete(long componentId, long reviewId) {

    Review reviewToDelete = reviewRepository.findById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    if (reviewToDelete.getComponent().getId() != componentId) {
      throw new NoSuchElementException("La reseña no pertenece a ese componente.");
    }

    reviewRepository.deleteById(reviewId);

  }

  /**
   * Validates and updates title, message, rating, and date ({@code Europe/Madrid}) of an existing review.
   * Accessible to users with the {@code ADMIN} role or matching {@link #isOwner(long, String)}.
   *
   * @param newReviewData Updated review values.
   * @param componentId Expected component identifier of the review.
   * @param reviewId Identifier of the review to update.
   * @return Updated {@link Review} entity.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the user is neither an administrator nor the review owner, or
   *         404 (Not Found) if the review does not exist.
   * @throws NoSuchElementException if the review does not belong to {@code componentId}.
   */
  @PreAuthorize("hasRole('ADMIN') or @reviewsService.isOwner(#reviewId, principal.username)")
  public Review updateReview(Review newReviewData, long componentId, long reviewId) {

    Review reviewToUpdate = reviewRepository.findById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    if (reviewToUpdate.getComponent().getId() != componentId) {
      throw new NoSuchElementException("La reseña no pertenece a ese componente.");
    }

    List<String> errors = validateReview(newReviewData);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    Review review = reviewRepository.findById(reviewId).orElseThrow();
    review.setTitle(newReviewData.getTitle());
    review.setMessage(newReviewData.getMessage());
    review.setRating(newReviewData.getRating());
    review.setDate(LocalDate.now(ZoneId.of("Europe/Madrid")));

    return reviewRepository.save(review);

  }

  /**
   * Checks whether a user has already submitted a review for a given component.
   *
   * @param componentId Identifier of the component.
   * @param userId Identifier of the user.
   * @return {@code true} if a review exists for the user and component, {@code false} otherwise.
   */
  public boolean hasUserReviewed(Long componentId, Long userId) {
    return reviewRepository.existsByComponentIdAndUserId(componentId, userId);
  }

  /**
   * Validates title, message, and rating (1 to 5) of a review.
   *
   * @param review Review entity to validate.
   * @return List of validation error messages, or an empty list if valid.
   */
  public List<String> validateReview(Review review) {

    List<String> errors = new ArrayList<>();

    validateRequiredField(review.getTitle(), "El título es obligatorio.", errors);
    validateRequiredField(review.getMessage(), "El mensaje es obligatorio.", errors);

    if (review.getRating() == null || review.getRating().toString().isEmpty()) {
      errors.add("La valoración es obligatoria.");
    } else {
      validateRating(review, errors);
    }

    return errors;

  }

  /**
   * Appends an error message if a required string field is {@code null} or empty.
   *
   * @param value Field value to check.
   * @param message Error message added when invalid.
   * @param errors Accumulator list of validation errors.
   */
  private void validateRequiredField(String value, String message, List<String> errors) {

    if (value == null || value.isEmpty()) {
      errors.add(message);
    }

  }

  /**
   * Validates that a review rating is between 1 and 5 inclusive.
   *
   * @param review Review containing the rating to check.
   * @param errors Accumulator list of validation errors.
   */
  public void validateRating(Review review, List<String> errors) {

    if ((review.getRating() < 1) || (review.getRating() > 5)) {
      errors.add("La valoración del producto ha de estar entre 1 y 5.");
    }

  }

  /**
   * Checks whether the principal username (expected to be a numeric user ID) matches the review author's ID.
   *
   * @param reviewId Identifier of the review.
   * @param usernameId Authenticated principal name representing the user ID.
   * @return {@code true} if the review exists and belongs to the user, {@code false} otherwise.
   * @throws NumberFormatException if {@code usernameId} cannot be parsed as a {@code Long}.
   */
  public boolean isOwner(long reviewId, String usernameId) {

    Optional<Review> review = reviewRepository.findById(reviewId);

    return review.isPresent() && (review.get().getUser().getId().equals(Long.valueOf(usernameId)));
  }

  public ReviewDTO toDTO(Review review) {
    return reviewMapper.toDTO(review);
  }

  public Review toDomain(ReviewDTO reviewDTO) {
    return reviewMapper.toDomain(reviewDTO);
  }

}
