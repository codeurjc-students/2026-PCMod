package es.codeurjcstudents.pcmod.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import es.codeurjcstudents.pcmod.model.Image;

/**
 * Spring Data JPA repository for {@link Image} entities.
 */
public interface ImageRepository extends JpaRepository<Image, Long> {

}