package es.codeurjcstudents.pcmod.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import es.codeurjcstudents.pcmod.model.Review;

/**
 * Spring Data JPA repository for {@link Review} entities.
 */
public interface ReviewsRepository extends JpaRepository<Review, Long> {

  /**
   * Retrieves a paginated slice of reviews for a given component.
   *
   * @param id Identifier of the reviewed component.
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of matching {@link Review} entities, or an empty page if none exist.
   */
  Page<Review> findAllByComponentId(Long id, Pageable pageable);

  /**
   * Checks whether a review already exists for the given component and user.
   *
   * @param componentId Identifier of the component.
   * @param userId Identifier of the user.
   * @return {@code true} if a matching review exists, {@code false} otherwise.
   */
  boolean existsByComponentIdAndUserId(Long componentId, Long userId);

}