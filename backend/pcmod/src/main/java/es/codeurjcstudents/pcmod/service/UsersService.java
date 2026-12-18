package es.codeurjcstudents.pcmod.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.UserDTO;
import es.codeurjcstudents.pcmod.dto.UserFullDTO;
import es.codeurjcstudents.pcmod.dto.UserMapper;
import es.codeurjcstudents.pcmod.events.EventAction;
import es.codeurjcstudents.pcmod.events.RegisterEvent;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.repository.UsersRepository;

/**
 * Service layer for managing {@link User} accounts, profile images, credentials, and DTO conversions.
 */
@Service
public class UsersService {

  private final UserMapper userMapper;
  private final ImageService imagesService;
  private final UsersRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final ApplicationEventPublisher eventPublisher;

  private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
  private static final String PASS_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&\\-_])[A-Za-z\\d@$!%*?&\\-_]{8,}$";
  private static final String NOT_FOUND_MESSAGE = "Usuario no encontrado.";

  public UsersService(UsersRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper,
      ImageService imagesService, ApplicationEventPublisher eventPublisher) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.userMapper = userMapper;
    this.imagesService = imagesService;
    this.eventPublisher = eventPublisher;
  }

  /**
   * Retrieves a user by ID.
   *
   * @param id Identifier of the user.
   * @return Found {@link User} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the given ID.
   */
  public User getUser(long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }

  /**
   * Retrieves the profile image resource for a user, falling back to a default placeholder image when absent.
   *
   * @param id Identifier of the user.
   * @return {@link Resource} streaming the stored profile image, or {@code /sample_images/empty-profile-image.jpg}.
   * @throws SQLException if reading the binary stream from the database {@code Blob} fails.
   */
  public Resource getImageFile(long id) throws SQLException {

    Optional<Image> imageOptional = userRepository.findImageById(id);

    if (imageOptional.isPresent() && imageOptional.get().getImageFile() != null) {
      return new InputStreamResource(imageOptional.get().getImageFile().getBinaryStream());
    } else {
      return new ClassPathResource("/sample_images/empty-profile-image.jpg");
    }
  }

  /**
   * Retrieves a paginated list of all users. Requires the {@code ADMIN} role.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link User} entities.
   */
  @PreAuthorize("hasRole('ADMIN')")
  public Page<User> findAll(Pageable pageable) {
    return userRepository.findAll(pageable);
  }

  /**
   * Validates and registers a new user with the {@code REGISTERED_USER} role and an encoded password.
   *
   * @param user User entity containing registration profile fields.
   * @param rawPassword Plain-text password to validate and encode.
   * @return Saved {@link User} entity.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails.
   */
  @Transactional
  public User register(User user, String rawPassword) {

    List<String> errors = validateUser(user, rawPassword, null);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    User userToSave = new User(user.getName(), user.getSurname(), user.getUsername(), user.getAddress(),
        user.getEmail(), passwordEncoder.encode(rawPassword), "REGISTERED_USER");

    User savedUser = userRepository.save(userToSave);

    RegisterEvent registerEvent = new RegisterEvent(EventAction.USER_CREATED, savedUser.getName(), savedUser.getEmail());
    eventPublisher.publishEvent(registerEvent);

    return savedUser;
  }

/**
   * Validates and creates or replaces the profile image for a user.
   * Accessible to users with the {@code ADMIN} role or matching the target user ID.
   *
   * @param id Identifier of the user.
   * @param imageFile Uploaded multipart image file.
   * @return Saved or updated {@link Image} entity.
   * @throws IOException if reading the uploaded file stream fails.
   * @throws ResponseStatusException with status 400 (Bad Request) if the image file is invalid,
   *         or 404 (Not Found) if the user does not exist.
   */
  @PreAuthorize("hasRole('ADMIN') or principal.username == #id.toString()")
  public Image addUserImage(long id, MultipartFile imageFile) throws IOException {

    imagesService.validate(imageFile);

    User user = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
    Image image;

    if (user.getImage() == null) {
      image = imagesService.createImage(imageFile.getInputStream());
    } else {
      image = imagesService.replaceImageFile(user.getImage().getId(), imageFile.getInputStream());
    }

    user.setImage(image);

    return userRepository.save(user).getImage();
  }

  /**
   * Deletes a user by ID. Accessible to users with the {@code ADMIN} role or matching the target user ID.
   *
   * @param id Identifier of the user to delete.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the given ID.
   */
  @PreAuthorize("hasRole('ADMIN') or principal.username == #id.toString()")
  public void deleteUser(long id) {

    userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    userRepository.deleteById(id);

  }

  /**
   * Validates and updates profile data for an existing user, encoding a new password only when provided.
   * Accessible to users with the {@code ADMIN} role or matching the target user ID.
   *
   * @param newUserData Updated user field values.
   * @param rawPassword Optional new plain-text password; ignored when {@code null} or empty.
   * @param id Identifier of the user to update.
   * @return Updated {@link User} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if the user does not exist, or 400 (Bad Request) if validation fails.
   */
  @PreAuthorize("hasRole('ADMIN') or principal.username == #id.toString()")
  public User updateUser(User newUserData, String rawPassword, long id) {

    userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    List<String> errors = validateUser(newUserData, rawPassword, id);

    if (!errors.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validación fallida:\n• " + String.join("\n• ", errors));
    }

    User user = userRepository.findById(id).orElseThrow();
    user.setName(newUserData.getName());
    user.setSurname(newUserData.getSurname());
    user.setUsername(newUserData.getUsername());
    user.setAddress(newUserData.getAddress());
    user.setEmail(newUserData.getEmail());
    if (rawPassword != null && !rawPassword.isEmpty()) {
      user.setEncodedPassword(passwordEncoder.encode(rawPassword));
    }

    return userRepository.save(user);

  }

  /**
   * Validates required fields, username/email uniqueness, and password rules for registration or update.
   *
   * @param user User entity containing candidate values.
   * @param rawPassword Plain-text password (required when {@code id} is {@code null}, optional when updating).
   * @param id Existing user ID when validating an update, or {@code null} when registering a new user.
   * @return List of validation error messages, or an empty list if valid.
   * @throws java.util.NoSuchElementException if a non-null {@code id} does not match an existing user.
   */
  public List<String> validateUser(User user, String rawPassword, Long id) {

    List<String> errors = new ArrayList<>();
    User originalUser = null;

    if (id != null) {
      originalUser = userRepository.findById(id).orElseThrow();
    }

    validateRequiredField(user.getName(), "El nombre es obligatorio.", errors);
    validateRequiredField(user.getSurname(), "El apellido es obligatorio.", errors);
    validateRequiredField(user.getAddress(), "La dirección es obligatoria.", errors);

    if (user.getUsername() == null || user.getUsername().isEmpty()) {
      errors.add("El nombre de usuario es obligatorio.");
    } else {
      validateUsername(user, originalUser, errors);
    }

    if (user.getEmail() == null || user.getEmail().isEmpty()) {
      errors.add("El email es obligatorio.");
    } else {
      validateEmail(user, originalUser, errors);
    }

    if (id == null && (rawPassword == null || rawPassword.isEmpty())) {
      errors.add("La contraseña es obligatoria.");
    } else if (rawPassword != null && !rawPassword.isEmpty()) {
      validatePassword(rawPassword, errors);
    }

    return errors;

  }

  /**
   * Appends an error message if a string field is {@code null} or empty.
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
   * Validates that a new or changed username is not already taken by another user.
   *
   * @param user Candidate user data.
   * @param originalUser Existing user entity when updating, or {@code null} when creating.
   * @param errors Accumulator list of validation errors.
   */
  public void validateUsername(User user, User originalUser, List<String> errors) {

    boolean isNewUser = (originalUser == null);
    boolean usernameChanged = !isNewUser && !originalUser.getUsername().equals(user.getUsername());

    if ((isNewUser || usernameChanged) && userRepository.existsByUsername(user.getUsername())) {
      errors.add("El nombre de usuario ya existe.");
    }

  }

  /**
   * Validates email uniqueness (for new or changed addresses) and email syntax; skips format check if already taken.
   *
   * @param user Candidate user data.
   * @param originalUser Existing user entity when updating, or {@code null} when creating.
   * @param errors Accumulator list of validation errors.
   */
  public void validateEmail(User user, User originalUser, List<String> errors) {

    boolean isNewUser = (originalUser == null);
    boolean emailChanged = !isNewUser && !originalUser.getEmail().equals(user.getEmail());

    if ((isNewUser || emailChanged) && userRepository.existsByEmail(user.getEmail())) {
      errors.add("El email ya existe.");
      return;
    }

    if (!user.getEmail().matches(EMAIL_REGEX)) {
      errors.add("El formato del email no es válido. Debe seguir el formato: ejemplo@dominio.com.");
    }

  }

  /**
   * Validates password complexity (at least 8 characters, lowercase, uppercase, digit, and special character).
   *
   * @param rawPassword Plain-text password to validate.
   * @param errors Accumulator list of validation errors.
   */
  public void validatePassword(String rawPassword, List<String> errors) {

    if (!rawPassword.matches(PASS_REGEX)) {
      errors.add(
          "La contraseña debe tener al menos 8 caracteres, incluir una mayúscula, una minúscula, un número y un carácter especial (@$!%*?&-_).");
    }

  }

  public UserDTO toDTO(User user) {
    return userMapper.toDTO(user);
  }

  public User toDomainFromFullDTO(UserFullDTO userFullDTO) {
    return userMapper.toDomainFromFullDTO(userFullDTO);
  }

}