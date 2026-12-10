package es.codeurjcstudents.pcmod.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.model.User;

/**
 * Spring Data JPA repository for {@link User} entities.
 */
public interface UsersRepository extends JpaRepository<User, Long> {

  /**
   * Finds a user by email address.
   *
   * @param email Email address to search for.
   * @return {@link Optional} containing the matching {@link User}, or empty if none is found.
   */
  Optional<User> findByEmail(String email);

  /**
   * Checks whether a user with the given username exists.
   *
   * @param username Username to check.
   * @return {@code true} if a user with that username exists, {@code false} otherwise.
   */
  boolean existsByUsername(String username);

  /**
   * Checks whether a user with the given email address exists.
   *
   * @param email Email address to check.
   * @return {@code true} if a user with that email exists, {@code false} otherwise.
   */
  boolean existsByEmail(String email);

  /**
   * Retrieves the profile {@link Image} associated with a user ID.
   *
   * @param id Identifier of the user.
   * @return {@link Optional} containing the user's {@link Image}, or empty if the user has no image or does not exist.
   */
  @Query("SELECT u.image from UserTable u WHERE u.id = :id")
  Optional<Image> findImageById(long id);
}
