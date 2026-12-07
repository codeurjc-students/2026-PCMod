package es.codeurjcstudents.pcmod.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.User;

/**
 * Spring Data JPA repository for {@link Order} entities.
 */
public interface OrdersRepository extends JpaRepository<Order, Long> {

  /**
   * Finds an order by ID and eagerly loads its {@code items} collection via {@link EntityGraph}.
   *
   * @param id Identifier of the order.
   * @return {@link Optional} containing the matching {@link Order}, or empty if none is found.
   */
  @Override
  @EntityGraph(attributePaths = {"items"})
  Optional<Order> findById(Long id);

  /**
   * Retrieves a paginated list of orders for a user with {@code items} fetched via {@link EntityGraph}.
   *
   * @param user Customer whose orders are requested.
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of matching {@link Order} entities, or an empty page if none exist.
   */
  @EntityGraph(attributePaths = {"items"})
  Page<Order> findAllByUser(User user, Pageable pageable);

}