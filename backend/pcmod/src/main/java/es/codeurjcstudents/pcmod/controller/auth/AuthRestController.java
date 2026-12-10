package es.codeurjcstudents.pcmod.controller.auth;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import es.codeurjcstudents.pcmod.dto.UserDTO;
import es.codeurjcstudents.pcmod.dto.UserFullDTO;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.security.jwt.AuthResponse;
import es.codeurjcstudents.pcmod.security.jwt.AuthResponse.Status;
import es.codeurjcstudents.pcmod.service.UsersService;
import es.codeurjcstudents.pcmod.security.jwt.LoginRequest;
import es.codeurjcstudents.pcmod.security.jwt.UserLoginService;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST controller exposing authentication and registration endpoints under {@code /api/v1/auth}.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthRestController {

  /**
   * Service handling login, token refresh, and logout operations.
   */
  @Autowired
  private UserLoginService userLoginService;

  /**
   * Service handling user registration, validation, and DTO conversions.
   */
  @Autowired
  private UsersService userService;

  /**
   * Authenticates a user with login credentials and writes authentication cookies or headers to the response.
   *
   * @param loginRequest Credentials payload for authentication.
   * @param response HTTP response used to attach authentication cookies or headers.
   * @return {@link ResponseEntity} containing the {@link AuthResponse}.
   */
  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(
      @RequestBody LoginRequest loginRequest,
      HttpServletResponse response) {

    return userLoginService.login(response, loginRequest);
  }

  /**
   * Refreshes authentication tokens using the optional {@code RefreshToken} cookie.
   *
   * @param refreshToken Value of the {@code RefreshToken} cookie, or {@code null} if absent.
   * @param response HTTP response used to update authentication cookies or headers.
   * @return {@link ResponseEntity} containing the {@link AuthResponse}.
   */
  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refreshToken(
      @CookieValue(name = "RefreshToken", required = false) String refreshToken, HttpServletResponse response) {

    return userLoginService.refresh(response, refreshToken);
  }

  /**
   * Logs out the current session by clearing authentication cookies or headers on the response.
   *
   * @param response HTTP response used to clear authentication cookies or headers.
   * @return {@link ResponseEntity} with status 200 (OK) and an {@link AuthResponse} indicating success.
   */
  @PostMapping("/logout")
  public ResponseEntity<AuthResponse> logOut(HttpServletResponse response) {
    return ResponseEntity.ok(new AuthResponse(Status.SUCCESS, userLoginService.logout(response)));
  }

  /**
   * Registers a new user account and returns status 201 (Created) with its {@code Location} URI and {@link UserDTO}.
   *
   * @param userFullDTO Registration payload containing user profile fields and plain-text password.
   * @return {@link ResponseEntity} with status 201 (Created), {@code Location} header pointing to {@code /api/v1/users/{id}},
   *         and the created {@link UserDTO}.
   * @throws org.springframework.web.server.ResponseStatusException with status 400 (Bad Request) if validation fails,
   *         or 409 (Conflict) if the username or email is already in use.
   */
  @PostMapping("/register")
  public ResponseEntity<UserDTO> register(@RequestBody UserFullDTO userFullDTO) {

    User user = userService.toDomainFromFullDTO(userFullDTO);
    User createdUser = userService.register(user, userFullDTO.password());

    URI location = fromCurrentContextPath().path("/api/v1/users/{id}")
        .buildAndExpand(createdUser.getId()).toUri();

    return ResponseEntity.created(location).body(userService.toDTO(createdUser));

  }

}