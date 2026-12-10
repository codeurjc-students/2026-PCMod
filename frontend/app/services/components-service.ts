import type ComponentDTO from "~/dtos/ComponentDTO";
import type ImageDTO from "~/dtos/ImageDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/components";
const PAGE_SIZE = 10;

/**
 * Paginated component listing result returned by {@link getComponents}.
 *
 * @property {ComponentDTO[]} items Component records on the requested page.
 * @property {boolean} hasNext `true` when additional pages exist after the current one (`!data.last`).
 */
export type ComponentsPageResult = {
  items: ComponentDTO[];
  hasNext: boolean;
};

/**
 * Fetches a page of components from `/api/v1/components/` with a fixed page size of `10`,
 * returning empty items and `hasNext: false` if `data.content` is not an array.
 *
 * @param page Zero-based page index to fetch.
 * @returns Promise resolving to a {@link ComponentsPageResult}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getComponents(page: number): Promise<ComponentsPageResult> {
  const data = await request<any>(`${API_URL}/?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}

/**
 * Fetches recently added components from `/api/v1/components/recent`,
 * returning an empty array when the response is not an array.
 *
 * @returns Promise resolving to an array of {@link ComponentDTO} items.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getRecentComponents(): Promise<ComponentDTO[]> {
  const data = await request<ComponentDTO[]>(`${API_URL}/recent`);

  return Array.isArray(data) ? data : [];
}

/**
 * Fetches a single component by ID from `/api/v1/components/{id}`.
 *
 * @param id Identifier of the component to retrieve.
 * @returns Promise resolving to the matching {@link ComponentDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getComponent(id: number): Promise<ComponentDTO> {
  return request<ComponentDTO>(`${API_URL}/${id}`);
}

/**
 * Creates a new component via `POST /api/v1/components/`.
 *
 * @param name Component display name.
 * @param description Component specification or description.
 * @param type Component category key.
 * @param brand Manufacturer or brand name.
 * @param price Component unit price.
 * @param stock Available stock quantity.
 * @returns Promise resolving to the created {@link ComponentDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function createComponent(name: string, description: string, type: string, brand: string, price: number, stock: number): Promise<ComponentDTO> {
  return request<ComponentDTO>(`${API_URL}/`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name,
      description,
      type,
      brand,
      price,
      stock,
    }),
  });
}

/**
 * Uploads an image for a component via `POST /api/v1/components/{id}/image`
 * using `FormData` with field `imageFile`.
 *
 * @param id Identifier of the target component.
 * @param image Image file to upload.
 * @returns Promise resolving to the {@link ImageDTO} of the uploaded image.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function addImage(id: number, image: File): Promise<ImageDTO> {
  const formData = new FormData();
  formData.append("imageFile", image);

  return request<ImageDTO>(`${API_URL}/${id}/image`, {
    method: "POST",
    body: formData,
  });
}

/**
 * Deletes a component by ID via `DELETE /api/v1/components/{id}`.
 *
 * @param id Identifier of the component to delete.
 * @returns Promise that resolves when the component is deleted.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function deleteComponent(id: number): Promise<void> {
  return request<void>(`${API_URL}/${id}`, {
    method: "DELETE",
  });
}

/**
 * Updates an existing component via `PUT /api/v1/components/{id}`.
 *
 * @param id Identifier of the component to update.
 * @param name Updated component display name.
 * @param description Updated component specification or description.
 * @param type Updated component category key.
 * @param brand Updated manufacturer or brand name.
 * @param price Updated unit price.
 * @param stock Updated stock quantity.
 * @returns Promise resolving to the updated {@link ComponentDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function updateComponent(id: number, name: string, description: string, type: string, brand: string, price: number, stock: number): Promise<ComponentDTO> {
  return request<ComponentDTO>(`${API_URL}/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      name,
      description,
      type,
      brand,
      price,
      stock,
    }),
  });
}

/**
 * Retrieves all available component type identifiers from `/api/v1/component-types`.
 *
 * @returns Promise resolving to an array of component type strings.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getComponentTypes(): Promise<string[]> {
  return request<string[]>("/api/v1/component-types");
}