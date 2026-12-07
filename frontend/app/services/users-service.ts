import type ImageDTO from "~/dtos/ImageDTO";
import type UserDTO from "~/dtos/UserDTO";
import type UserPublicDTO from "~/dtos/UserPublicDTO";

const API_USERS_URL = "/api/v1/users";
const API_AUTH_URL = "/api/v1/auth";
const PAGE_SIZE = 10;

/**
 * Resolves the application base URL from `window.location.origin`, falling back to
 * `"https://localhost:443"` when running without a browser origin.
 *
 * @returns Resolved base URL string.
 */
function getBaseUrl(): string {
  const baseUrl = typeof window !== "undefined" && window.location.origin
    ? window.location.origin
    : "https://localhost:443";
  return baseUrl;
}

/**
 * Custom error representing a failed HTTP response with a numeric status code.
 *
 * @property {number} status HTTP status code returned by the response.
 */
export class HttpError extends Error {

  status: number;

  /**
   * Creates a new {@link HttpError} instance.
   *
   * @param status HTTP status code associated with the error.
   * @param message Optional error message; defaults to `HTTP <status>`.
   */
  constructor(status: number, message?: string) {
    super(message ?? `HTTP ${status}`);
    this.status = status;
  }

}

/**
 * Paginated user listing result returned by {@link getUsers}.
 *
 * @property {UserDTO[]} items User records on the requested page.
 * @property {boolean} hasNext `true` when additional pages exist after the current one (`!data.last`).
 */
export type UsersPageResult = {
  items: UserDTO[];
  hasNext: boolean;
};

/**
 * Checks the current session by requesting `/api/v1/users/me`.
 *
 * @returns Promise resolving to the {@link UserDTO} of the logged-in user.
 * @throws {@link HttpError} When the response status is not OK.
 */
export async function reqIsLogged(): Promise<UserDTO> {

  const url = new URL(`${API_USERS_URL}/me`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new HttpError(res.status);
  }

  return await res.json();
}

/**
 * Authenticates a user via `POST /api/v1/auth/login` by sending `email` as `username` and `pass` as `password`.
 *
 * @param email Login email sent in the `username` field.
 * @param pass User password.
 * @returns Promise that resolves when login succeeds.
 * @throws {Error} When the login request fails.
 */
export async function logIn(email: string, pass: string): Promise<void> {

  const url = new URL(`${API_AUTH_URL}/login`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username: email, password: pass }),
  });

  if (!res.ok) {
    throw new Error("Hubo un error al iniciar sesión.");
  }

}

/**
 * Logs out the current user via `POST /api/v1/auth/logout`.
 *
 * @returns Promise that resolves when logout succeeds.
 * @throws {Error} When the logout request fails.
 */
export async function logOut(): Promise<void> {

  const url = new URL(`${API_AUTH_URL}/logout`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: "POST",
  });

  if (!res.ok) {
    throw new Error("Hubo un error al cerrar sesión.");
  }

}

/**
 * Registers a new user account via `POST /api/v1/auth/register`.
 *
 * @param name User first name.
 * @param surname User last name.
 * @param username Login username.
 * @param address User postal or shipping address.
 * @param email User email address.
 * @param password User password.
 * @returns Promise resolving to the {@link UserDTO} of the created user.
 * @throws {Error} When registration fails, using `error.message` from a JSON error response if available.
 */
export async function register(name: string, surname: string, username: string, address: string, email: string, password: string): Promise<UserDTO> {

  const url = new URL(`${API_AUTH_URL}/register`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name,
      surname,
      username,
      address,
      email,
      password
    }),
  });

  if (!res.ok) {
    let message: string | undefined;

    try {
      const error = await res.json();
      message = typeof error.message === "string" ? error.message : undefined;
    } catch {
      message = undefined;
    }

    throw new Error(message ?? "Hubo un error al registrarse.");
  }

  return await res.json();

}

/**
 * Fetches the authenticated user's profile from `/api/v1/users/me`.
 *
 * @returns Promise resolving to the {@link UserDTO} of the currently logged-in user.
 * @throws {Error} When the request fails or the user is not authenticated.
 */
export async function getUser(): Promise<UserDTO> {

  const url = new URL(`${API_USERS_URL}/me`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar la página de perfil");
  }

  return await res.json();

}

/**
 * Fetches public profile data for a user from `/api/v1/users/{id}/public`.
 *
 * @param id Identifier of the target user.
 * @returns Promise resolving to the {@link UserPublicDTO} of the user.
 * @throws {Error} When the request fails.
 */
export async function getPublicUser(id: number): Promise<UserPublicDTO> {

  const url = new URL(`${API_USERS_URL}/${id}/public`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar el usuario.");
  }

  return await res.json();

}

/**
 * Fetches a page of users from `/api/v1/users/all` with a fixed page size of `10`,
 * returning empty items and `hasNext: false` if `data.content` is not an array.
 *
 * @param page Zero-based page index to fetch.
 * @returns Promise resolving to a {@link UsersPageResult}.
 * @throws {Error} When the request fails.
 */
export async function getUsers(page: number): Promise<UsersPageResult> {

  const url = new URL(`${API_USERS_URL}/all?page=${page}&size=${PAGE_SIZE}`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar los usuarios.");
  }

  const data = await res.json();

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };

}

/**
 * Uploads a profile image for a user via `POST /api/v1/users/{id}/image` using `FormData` (`imageFile`).
 *
 * @param id Identifier of the user receiving the image.
 * @param image Image file to upload.
 * @returns Promise resolving to the {@link ImageDTO} of the uploaded image.
 * @throws {Error} When the upload request fails.
 */
export async function addImage(id: number, image: File): Promise<ImageDTO> {

  const formData = new FormData();
  formData.append('imageFile', image);

  const url = new URL(`${API_USERS_URL}/${id}/image`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: 'POST',
    body: formData
  });

  if (!res.ok) {
    throw new Error("Hubo un error al subir la imagen. Solo se permiten imágenes JPEG, PNG y WebP.");
  }

  return await res.json();

}

/**
 * Deletes a user account via `DELETE /api/v1/users/{id}`.
 *
 * @param id Identifier of the user to delete.
 * @returns Promise that resolves when the user is deleted.
 * @throws {Error} When the delete request fails.
 */
export async function deleteUser(id: number): Promise<void> {

  const url = new URL(`${API_USERS_URL}/${id}`, getBaseUrl());
  const response = await fetch(url.toString(), {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error("Hubo un error al borrar la cuenta.");
  }

}

/**
 * Updates a user's profile fields via `PUT /api/v1/users/{id}`.
 *
 * @param id Identifier of the user to update.
 * @param name Updated first name.
 * @param surname Updated last name.
 * @param username Updated login username.
 * @param address Updated postal or shipping address.
 * @param email Updated email address.
 * @param password Updated password.
 * @returns Promise resolving to the updated {@link UserDTO}.
 * @throws {Error} When the update fails, using `error.message` from a JSON error response if available.
 */
export async function updateUser(id: number, name: string, surname: string, username: string, address: string, email: string, password: string): Promise<UserDTO> {
  const url = new URL(`${API_USERS_URL}/${id}`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: 'PUT',
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      name,
      surname,
      username,
      address,
      email,
      password
    })
  });

  if (!res.ok) {
    let message: string | undefined;

    try {
      const error = await res.json();
      message = typeof error.message === "string" ? error.message : undefined;
    } catch {
      message = undefined;
    }

    throw new Error(message ?? "Hubo un error al actualizar el perfil.");
  }

  return await res.json();
}