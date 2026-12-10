package es.codeurjcstudents.pcmod.controller;

import java.io.IOException;
import java.net.URI;
import java.security.Principal;
import java.sql.SQLException;
import java.util.NoSuchElementException;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.dto.ImageDTO;
import es.codeurjcstudents.pcmod.dto.UserDTO;
import es.codeurjcstudents.pcmod.dto.UserFullDTO;
import es.codeurjcstudents.pcmod.dto.UserMapper;
import es.codeurjcstudents.pcmod.dto.UserPublicDTO;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.service.ImageService;
import es.codeurjcstudents.pcmod.service.UsersService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * REST controller exposing user profile, public user, user image, and user management endpoints
 * under {@code /api/v1/users}.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UsersRestController {

  /**
   * Service for user retrieval, registration, updates, deletion, and profile images.
   */
  @Autowired
  UsersService usersService;

  /**
   * Mapper for converting {@link User} entities into DTO representations.
   */
  @Autowired
  UserMapper userMapper;

  /**
   * Service for image creation, replacement, deletion, and validation.
   */
  @Autowired
  ImageService imagesService;

  /**
   * Retrieves profile details for the user associated with the request's security principal.
   *
   * @param request HTTP request providing the authenticated {@link Principal}.
   * @return {@link UserDTO} representing the authenticated user.
   * @throws NoSuchElementException if {@code request.getUserPrincipal()} is {@code null}.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with the principal ID.
   * @throws NumberFormatException if {@code principal.getName()} cannot be parsed as a {@code long}.
   */
  @GetMapping("/me")
  public UserDTO me(HttpServletRequest request) {

    Principal principal = request.getUserPrincipal();

    if (principal != null) {

      User user = usersService.getUser(Long.parseLong(principal.getName()));
      return userMapper.toDTO(user);

    } else {

      throw new NoSuchElementException();

    }
  }

  /**
   * Retrieves public profile information for a user by ID.
   *
   * @param id Identifier of the user.
   * @return {@link UserPublicDTO} containing public fields of the user.
   * @throws ResponseStatusException with status 404 (Not Found) if no user exists with {@code id}.
   */
  @GetMapping("/{id}/public")
  public UserPublicDTO getPublicUser(@PathVariable long id) {

    User userPublic = usersService.getUser(id);
    return userMapper.toPublicDTO(userPublic);

  }

  /**
   * Retrieves the profile image stream for a user by ID, defaulting to {@code image/jpeg}
   * if the media type cannot be inferred.
   *
   * @param id Identifier of the user.
   * @return {@link ResponseEntity} with status 200 (OK), image content type, and the image {@link Resource}.
   * @throws SQLException if reading the binary stream from the database fails.
   */
  @GetMapping("/{id}/image")
  public ResponseEntity<Resource> getUserImage(@PathVariable long id) throws SQLException {

    Resource imageFile = usersService.getImageFile(id);
    MediaType mediaType = MediaTypeFactory.getMediaType(imageFile).orElse(MediaType.IMAGE_JPEG);

    return ResponseEntity.ok().contentType(mediaType).body(imageFile);
  }

  /**
   * Retrieves a paginated list of all users.
   *
   * @param pageable Pagination and sorting parameters.
   * @return {@link Page} of {@link UserDTO} objects.
   */
  @GetMapping("/all")
  public Page<UserDTO> getAllUsers(Pageable pageable) {
    return usersService.findAll(pageable).map(user -> userMapper.toDTO(user));
  }

  /**
   * Validates and creates or replaces the profile image of a user via {@code POST} or {@code PUT},
   * returning status 201 (Created) with the image {@link ImageDTO}.
   *
   * @param id Identifier of the target user.
   * @param imageFile Uploaded multipart image file.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header, and {@link ImageDTO} with the image ID.
   * @throws IOException if reading or storing the uploaded image fails.
   * @throws ResponseStatusException with status 400 (Bad Request) if image validation fails,
   *         401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the caller is neither an administrator nor the target user, or
   *         404 (Not Found) if no user exists with {@code id}.
   */
  @RequestMapping(value = "/{id}/image", method = { RequestMethod.POST, RequestMethod.PUT })
  public ResponseEntity<ImageDTO> addUserImage(@PathVariable long id, @RequestParam MultipartFile imageFile)
      throws IOException {

    Image image = usersService.addUserImage(id, imageFile);

    URI location = fromCurrentRequest().buildAndExpand(id).toUri();

    return ResponseEntity.created(location).body(new ImageDTO(image.getId()));
  }

  /**
   * Deletes a user account by ID.
   *
   * @param id Identifier of the user to delete.
   * @throws ResponseStatusException with status 401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the caller is neither an administrator nor the target user, or
   *         404 (Not Found) if no user exists with {@code id}.
   */
  @DeleteMapping("/{id}")
  public void deleteUser(@PathVariable long id) {

    usersService.deleteUser(id);

  }

  /**
   * Validates and updates a user's profile data by ID, returning status 201 (Created) with its {@code Location} URI.
   *
   * @param updatedData Updated user details and optional password.
   * @param id Identifier of the user to update.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header for the updated user,
   *         and the updated {@link UserDTO}.
   * @throws ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         401 (Unauthorized) if the user is not authenticated,
   *         403 (Forbidden) if the caller is neither an administrator nor the target user, or
   *         404 (Not Found) if no user exists with {@code id}.
   */
  @PutMapping("/{id}")
  public ResponseEntity<UserDTO> updateUser(@RequestBody UserFullDTO updatedData, @PathVariable long id) {

    User newUserData = usersService.toDomainFromFullDTO(updatedData);
    User updatedUser = usersService.updateUser(newUserData, updatedData.password(), id);

    URI location = fromCurrentRequest().buildAndExpand(updatedUser.getId()).toUri();

    return ResponseEntity.created(location).body(usersService.toDTO(updatedUser));

  }

}