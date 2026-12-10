package es.codeurjcstudents.pcmod.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import es.codeurjcstudents.pcmod.dto.ComponentDTO;
import es.codeurjcstudents.pcmod.dto.ComponentMapper;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;

/**
 * Service layer for managing catalog {@link Component} entities, validation rules, images, and DTO conversions.
 */
@Service
public class ComponentsService {

  private final ComponentsRepository componentRepository;
  private final ComponentMapper componentMapper;
  private final ImageService imagesService;

  private static final String NOT_FOUND_MESSAGE = "Componente no encontrado.";

  public ComponentsService(ComponentsRepository componentRepository, ComponentMapper componentMapper,
      ImageService imagesService) {
    this.componentRepository = componentRepository;
    this.componentMapper = componentMapper;
    this.imagesService = imagesService;
  }

  /**
   * Retrieves a paginated list of all components.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link Component} entities.
   */
  public Page<Component> findAll(Pageable pageable) {
    return componentRepository.findAll(pageable);
  }

  /**
   * Retrieves up to three components ordered by ID descending.
   *
   * @return List of up to three most recently created {@link Component} entities.
   */
  public List<Component> findTop3MoreRecent() {
    return componentRepository.findTop3ByOrderByIdDesc();
  }

  /**
   * Retrieves a component by ID.
   *
   * @param id Identifier of the component.
   * @return Found {@link Component} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with the given ID.
   */
  public Component getComponent(long id) {
    return componentRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }

  /**
   * Retrieves the stored image stream for a component by ID.
   *
   * @param id Identifier of the component.
   * @return {@link Resource} streaming the component's image, or {@code null} if the component has no image or does not exist.
   * @throws SQLException if reading the binary stream from the database {@code Blob} fails.
   */
  public Resource getImageFile(long id) throws SQLException {

    Optional<Image> imageOptional = componentRepository.findImageById(id);

    if (imageOptional.isPresent() && imageOptional.get().getImageFile() != null) {
      return new InputStreamResource(imageOptional.get().getImageFile().getBinaryStream());
    }
    return null;

  }

  /**
   * Validates and persists a new component. Requires the {@code ADMIN} role.
   *
   * @param component Component entity to validate and save.
   * @return Saved {@link Component} entity.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public Component save(Component component) {

    List<String> errors = validateComponent(component, null);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    return componentRepository.save(component);
  }

  /**
   * Validates and creates or replaces the image of an existing component. Requires the {@code ADMIN} role.
   *
   * @param id Identifier of the component.
   * @param imageFile Uploaded multipart image file.
   * @return Saved or updated {@link Image} entity.
   * @throws IOException if reading the uploaded file stream or storing the image fails.
   * @throws ResponseStatusException with status 400 (Bad Request) if image validation fails.
   * @throws java.util.NoSuchElementException if no component exists with {@code id}.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public Image addComponentImage(long id, MultipartFile imageFile) throws IOException {

    imagesService.validate(imageFile);

    Component component = componentRepository.findById(id).orElseThrow();

    Image image;

    if (component.getImage() == null) {
      image = imagesService.createImage(imageFile.getInputStream());
    } else {
      image = imagesService.replaceImageFile(component.getImage().getId(), imageFile.getInputStream());
    }

    component.setImage(image);

    return componentRepository.save(component).getImage();
  }

  /**
   * Deletes a component by ID. Requires the {@code ADMIN} role.
   *
   * @param id Identifier of the component to delete.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with the given ID.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public void delete(long id) {

    componentRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    componentRepository.deleteById(id);

  }

  /**
   * Validates and updates fields of an existing component. Requires the {@code ADMIN} role.
   *
   * @param newComponentData Updated component values.
   * @param id Identifier of the component to update.
   * @return Updated {@link Component} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if no component exists with {@code id},
   *         or 400 (Bad Request) if validation fails.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public Component updateComponent(Component newComponentData, long id) {

    componentRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    List<String> errors = validateComponent(newComponentData, id);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    Component component = componentRepository.findById(id).orElseThrow();
    component.setName(newComponentData.getName());
    component.setDescription(newComponentData.getDescription());
    component.setBrand(newComponentData.getBrand());
    component.setType(newComponentData.getType());
    component.setPrice(newComponentData.getPrice());
    component.setStock(newComponentData.getStock());

    return componentRepository.save(component);

  }

  /**
   * Validates required fields, unique component name, positive price, and non-negative stock.
   *
   * @param component Component entity to validate.
   * @param id Existing component ID when updating, or {@code null} when creating a new component.
   * @return List of validation error messages, or an empty list if valid.
   * @throws java.util.NoSuchElementException if a non-null {@code id} does not match an existing component.
   * @throws NullPointerException if {@code component.getType()} is {@code null}.
   */
  public List<String> validateComponent(Component component, Long id) {

    List<String> errors = new ArrayList<>();
    Component originalComponent = null;

    if (id != null) {
      originalComponent = componentRepository.findById(id).orElseThrow();
    }

    if (component.getName() == null || component.getName().isEmpty()) {
      errors.add("El nombre del componente es obligatorio.");
    } else {
      validateName(component, originalComponent, errors);
    }

    validateRequiredField(component.getDescription(), "La descripción es obligatoria.", errors);
    validateRequiredField(component.getBrand(), "La marca es obligatoria.", errors);
    validateRequiredField(component.getType().toString(), "El tipo es obligatoria.", errors);

    if (component.getPrice() == null || component.getPrice().toString().isEmpty()) {
      errors.add("El precio es obligatorio.");
    } else {
      validatePrice(component, errors);
    }

    if (component.getStock() == null || component.getStock().toString().isEmpty()) {
      errors.add("El stock es obligatorio.");
    } else {
      validateStock(component, errors);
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
   * Validates that a new or changed component name is not already used by another component.
   *
   * @param component Candidate component data.
   * @param originalComponent Existing component when updating, or {@code null} when creating.
   * @param errors Accumulator list of validation errors.
   */
  public void validateName(Component component, Component originalComponent, List<String> errors) {

    boolean isNewComponent = (originalComponent == null);
    boolean nameChanged = !isNewComponent && !originalComponent.getName().equals(component.getName());

    if ((isNewComponent || nameChanged) && componentRepository.existsByName(component.getName())) {
      errors.add("Ya existe un componente con ese nombre.");
    }

  }

  /**
   * Validates that the component price is strictly greater than zero.
   *
   * @param component Component containing the price to check.
   * @param errors Accumulator list of validation errors.
   */
  public void validatePrice(Component component, List<String> errors) {

    if (component.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
      errors.add("El precio del producto ha de ser mayor de 0.00 €.");
    }

  }

  /**
   * Validates that the component stock is zero or greater.
   *
   * @param component Component containing the stock to check.
   * @param errors Accumulator list of validation errors.
   */
  public void validateStock(Component component, List<String> errors) {

    if (component.getStock() < 0) {
      errors.add("El stock del producto ha de ser 0 o mayor.");
    }

  }

  public ComponentDTO toDTO(Component component) {
    return componentMapper.toDTO(component);
  }

  public Component toDomain(ComponentDTO componentDTO) {
    return componentMapper.toDomain(componentDTO);
  }
}
