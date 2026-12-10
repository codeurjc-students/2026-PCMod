package es.codeurjcstudents.pcmod.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.User;

/**
 * Spring Data JPA repository for {@link Cart} entities.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {

  /**
   * Finds the shopping cart for a given user, eagerly loading its {@code items} via {@link EntityGraph}.
   *
   * @param user Owner of the shopping cart.
   * @return {@link Optional} containing the user's {@link Cart}, or empty if none is found.
   */
  @EntityGraph(attributePaths = {"items"})
  Optional<Cart> findByUser(User user);

}