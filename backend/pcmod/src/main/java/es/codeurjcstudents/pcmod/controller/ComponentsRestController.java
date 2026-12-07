package es.codeurjcstudents.pcmod.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;

import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;

import es.codeurjcstudents.pcmod.dto.ComponentDTO;
import es.codeurjcstudents.pcmod.dto.ImageDTO;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.service.ComponentsService;

/**
 * REST controller exposing catalog component and component image endpoints under {@code /api/v1/components}.
 */
@RestController
@RequestMapping("/api/v1/components")
public class ComponentsRestController {

  /**
   * Service for managing components, validation, images, and DTO conversions.
   */
  @Autowired
  private ComponentsService componentService;

  /**
   * Retrieves a paginated list of all components.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link ComponentDTO} objects.
   */
  @GetMapping("/")
  public Page<ComponentDTO> findAll(Pageable pageable) {
    return componentService.findAll(pageable).map(component -> componentService.toDTO(component));
  }

  /**
   * Retrieves up to three most recently added components ordered by ID descending.
   *
   * @return List of up to three {@link ComponentDTO} objects.
   */
  @GetMapping("/recent")
  public List<ComponentDTO> findTop3MoreRecent() {
    return componentService.findTop3MoreRecent().stream().map(componentService::toDTO).toList();
  }

  /**
   * Retrieves a component by ID.
   *
   * @param id Identifier of the component.
   * @return {@link ResponseEntity} with status 200 (OK) and the requested {@link ComponentDTO}.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with {@code id}.
   */
  @GetMapping("/{id}")
  public ResponseEntity<ComponentDTO> getComponent(@PathVariable long id) {

    Component component = componentService.getComponent(id);

    return ResponseEntity.ok(componentService.toDTO(component));
  }

  /**
   * Retrieves the stored image binary stream for a component by ID, defaulting to {@code image/jpeg}
   * if the media type cannot be inferred.
   *
   * @param id Identifier of the component.
   * @return {@link ResponseEntity} with status 200 (OK), image content type, and the image {@link Resource}.
   * @throws SQLException if reading the binary stream from the database fails.
   */
  @GetMapping("/{id}/image")
  public ResponseEntity<Resource> getComponentImage(@PathVariable long id) throws SQLException {

    Resource imageFile = componentService.getImageFile(id);
    MediaType mediaType = MediaTypeFactory.getMediaType(imageFile).orElse(MediaType.IMAGE_JPEG);

    return ResponseEntity.ok().contentType(mediaType).body(imageFile);
  }

  /**
   * Validates and creates a new component, returning status 201 (Created) with its {@code Location} URI.
   *
   * @param componentDTO Component data for the new entity.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header for the created component,
   *         and the persisted {@link ComponentDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails.
   */
  @PostMapping("/")
  public ResponseEntity<ComponentDTO> createComponent(@RequestBody ComponentDTO componentDTO) {

    Component component = componentService.toDomain(componentDTO);
    componentService.save(component);

    URI location = fromCurrentRequest().path("/{id}").buildAndExpand(component.getId()).toUri();

    return ResponseEntity.created(location).body(componentService.toDTO(component));
  }

  /**
   * Validates and creates or replaces the image of an existing component via {@code POST} or {@code PUT},
   * returning status 201 (Created) with the image {@link ImageDTO}.
   *
   * @param id Identifier of the component.
   * @param imageFile Uploaded multipart image file.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header, and {@link ImageDTO} with the image ID.
   * @throws IOException if reading or storing the uploaded image fails.
   * @throws ResponseStatusException with status 400 (Bad Request) if image validation fails.
   * @throws NoSuchElementException if no component exists with {@code id}.
   */
  @RequestMapping(value = "/{id}/image", method = { RequestMethod.POST, RequestMethod.PUT })
  public ResponseEntity<ImageDTO> addComponentImage(@PathVariable long id, @RequestParam MultipartFile imageFile)
      throws IOException {

    Image image = componentService.addComponentImage(id, imageFile);

    URI location = fromCurrentRequest().buildAndExpand(id).toUri();

    return ResponseEntity.created(location).body(new ImageDTO(image.getId()));
  }

  /**
   * Deletes a component by ID.
   *
   * @param id Identifier of the component to delete.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with {@code id}.
   */
  @DeleteMapping("/{id}")
  public void deleteComponent(@PathVariable long id) {

    componentService.delete(id);

  }

  /**
   * Validates and updates an existing component by ID, returning status 201 (Created) with its {@code Location} URI.
   *
   * @param updatedData Updated component values.
   * @param id Identifier of the component to update.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header, and the updated {@link ComponentDTO}.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with {@code id},
   *         or 400 (Bad Request) if validation fails.
   */
  @PutMapping("/{id}")
  public ResponseEntity<ComponentDTO> updateComponent(@RequestBody ComponentDTO updatedData, @PathVariable long id) {

    Component newComponentData = componentService.toDomain(updatedData);
    Component updatedComponent = componentService.updateComponent(newComponentData, id);

    URI location = fromCurrentRequest().buildAndExpand(updatedComponent.getId()).toUri();

    return ResponseEntity.created(location).body(componentService.toDTO(updatedComponent));

  }

}
