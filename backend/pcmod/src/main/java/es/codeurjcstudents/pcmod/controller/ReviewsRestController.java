package es.codeurjcstudents.pcmod.controller;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;

import java.net.URI;
import java.security.Principal;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.ReviewDTO;
import es.codeurjcstudents.pcmod.model.Review;
import es.codeurjcstudents.pcmod.service.ReviewsService;

/**
 * REST controller exposing review management endpoints under {@code /api/v1/components/{id}/reviews}.
 */
@RestController
@RequestMapping("/api/v1/components/{id}/reviews")
public class ReviewsRestController {

  /**
   * Service for managing reviews, validation, ownership checks, and DTO conversions.
   */
  @Autowired
  private ReviewsService reviewsService;

  /**
   * Retrieves a paginated list of reviews for a given component.
   *
   * @param id Identifier of the component.
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link ReviewDTO} objects for the component.
   */
  @GetMapping("/")
  public Page<ReviewDTO> findAllByComponent(@PathVariable long id, Pageable pageable) {
    return reviewsService.findAllByComponent(id, pageable).map(reviewsService::toDTO);
  }

  /**
   * Checks whether the authenticated user has already submitted a review for the given component.
   * Returns {@code false} if {@code principal} is {@code null}.
   *
   * @param id Identifier of the component.
   * @param principal Authenticated security principal whose name is the numeric user ID, or {@code null}.
   * @return {@link ResponseEntity} with status 200 (OK) and {@code true} if a review exists, {@code false} otherwise.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code long}.
   */
  @GetMapping("/has-reviewed")
  public ResponseEntity<Boolean> hasUserReviewed(@PathVariable long id, Principal principal) {

    if (principal == null) {
      return ResponseEntity.ok(false);
    }

    return ResponseEntity.ok(reviewsService.hasUserReviewed(id, Long.parseLong(principal.getName())));
  }

  /**
   * Validates and creates a new review for a component by the authenticated user,
   * returning status 201 (Created) with its {@code Location} URI.
   *
   * @param reviewDTO Review payload containing title, message, and rating.
   * @param id Identifier of the component being reviewed.
   * @param principal Authenticated security principal whose name is the numeric user ID.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header for the created review,
   *         and the saved {@link ReviewDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         404 (Not Found) if the user or component does not exist, or
   *         409 (Conflict) if the user has already reviewed this component.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code Long}.
   */
  @PostMapping("/")
  public ResponseEntity<ReviewDTO> createReview(@RequestBody ReviewDTO reviewDTO, @PathVariable long id, Principal principal) {

    Review review = reviewsService.toDomain(reviewDTO);

    reviewsService.save(review, Long.valueOf(principal.getName()), id);

    URI location = fromCurrentRequest().path("/{id}").buildAndExpand(review.getId()).toUri();

    return ResponseEntity.created(location).body(reviewsService.toDTO(review));
  }

  /**
   * Deletes an existing review for a component if it belongs to {@code id}.
   *
   * @param id Expected component identifier of the review.
   * @param reviewId Identifier of the review to delete.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the user is neither an administrator nor the review owner, or
   *         404 (Not Found) if the review does not exist.
   * @throws NoSuchElementException if the review does not belong to {@code id}.
   */
  @DeleteMapping("/{reviewId}")
  public void deleteReview(@PathVariable long id, @PathVariable long reviewId) {
    reviewsService.delete(id, reviewId);
  }

  /**
   * Validates and updates an existing review for a component, returning status 201 (Created)
   * with its {@code Location} URI.
   *
   * @param updatedData Updated review values.
   * @param id Expected component identifier of the review.
   * @param reviewId Identifier of the review to update.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header, and the updated {@link ReviewDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the user is neither an administrator nor the review owner, or
   *         404 (Not Found) if the review does not exist.
   * @throws NoSuchElementException if the review does not belong to {@code id}.
   */
  @PutMapping("/{reviewId}")
  public ResponseEntity<ReviewDTO> updateReview(@RequestBody ReviewDTO updatedData, @PathVariable long id, @PathVariable long reviewId) {

    Review newReviewData = reviewsService.toDomain(updatedData);
    Review updatedReview = reviewsService.updateReview(newReviewData, id, reviewId);

    URI location = fromCurrentRequest().buildAndExpand(updatedReview.getId()).toUri();

    return ResponseEntity.created(location).body(reviewsService.toDTO(updatedReview));

  }

}
