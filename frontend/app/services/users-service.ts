import type ImageDTO from "~/dtos/ImageDTO";
import type UserDTO from "~/dtos/UserDTO";
import type UserPublicDTO from "~/dtos/UserPublicDTO";

const API_USERS_URL = "/api/v1/users";
const API_AUTH_URL = "/api/v1/auth";
const PAGE_SIZE = 10;

function getBaseUrl(): string {
  const baseUrl = typeof window !== "undefined" && window.location.origin
    ? window.location.origin
    : "https://localhost:443";
  return baseUrl;
}

export class HttpError extends Error {

  status: number;

  constructor(status: number, message?: string) {
    super(message ?? `HTTP ${status}`);
    this.status = status;
  }

}

export type UsersPageResult = {
  items: UserDTO[];
  hasNext: boolean;
};

export async function reqIsLogged(): Promise<UserDTO> {

  const url = new URL(`${API_USERS_URL}/me`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new HttpError(res.status);
  }

  return await res.json();
}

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

export async function logOut(): Promise<void> {

  const url = new URL(`${API_AUTH_URL}/logout`, getBaseUrl());
  const res = await fetch(url.toString(), {
    method: "POST",
  });

  if (!res.ok) {
    throw new Error("Hubo un error al cerrar sesión.");
  }

}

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

export async function getUser(): Promise<UserDTO> {

  const url = new URL(`${API_USERS_URL}/me`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar la página de perfil");
  }

  return await res.json();

}

export async function getPublicUser(id: number): Promise<UserPublicDTO> {

  const url = new URL(`${API_USERS_URL}/${id}/public`, getBaseUrl());
  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar el usuario.");
  }

  return await res.json();

}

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

export async function deleteUser(id: number): Promise<void> {

  const url = new URL(`${API_USERS_URL}/${id}`, getBaseUrl());
  const response = await fetch(url.toString(), {
    method: "DELETE",
  });

  if (!response.ok) {
    throw new Error("Hubo un error al borrar la cuenta.");
  }

}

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