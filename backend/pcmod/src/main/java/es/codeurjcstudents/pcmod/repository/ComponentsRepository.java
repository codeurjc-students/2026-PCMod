package es.codeurjcstudents.pcmod.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Image;
import jakarta.persistence.LockModeType;

/**
 * Spring Data JPA repository for {@link Component} entities.
 */
public interface ComponentsRepository extends JpaRepository<Component, Long> {

  /**
   * Retrieves up to three components ordered by ID descending (typically the most recently created entries).
   *
   * @return List of up to three {@link Component} entities, or an empty list if none exist.
   */
  List<Component> findTop3ByOrderByIdDesc();

  /**
   * Retrieves the {@link Image} associated with a component ID.
   *
   * @param id Identifier of the component.
   * @return {@link Optional} containing the component's {@link Image}, or empty if the component has no image or does not exist.
   */
  @Query("SELECT c.image from Component c WHERE c.id = :id")
  Optional<Image> findImageById(long id);

  /**
   * Checks whether a component with the given name exists.
   *
   * @param name Component name to check.
   * @return {@code true} if a matching component exists, {@code false} otherwise.
   */
  boolean existsByName(String name);

  /**
   * Finds a component by ID using a pessimistic write lock ({@link LockModeType#PESSIMISTIC_WRITE});
   * requires an active transaction.
   *
   * @param id Identifier of the component.
   * @return {@link Optional} containing the locked {@link Component}, or empty if none is found.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT c FROM Component c WHERE c.id = :id")
  Optional<Component> findByIdWithLock(long id);

}