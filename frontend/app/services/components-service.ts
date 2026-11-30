import type ComponentDTO from "~/dtos/ComponentDTO";
import type ImageDTO from "~/dtos/ImageDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/components";
const PAGE_SIZE = 10;

export type ComponentsPageResult = {
  items: ComponentDTO[];
  hasNext: boolean;
};

export async function getComponents(page: number): Promise<ComponentsPageResult> {
  const data = await request<any>(`${API_URL}/?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}

export async function getRecentComponents(): Promise<ComponentDTO[]> {
  const data = await request<ComponentDTO[]>(`${API_URL}/recent`);

  return Array.isArray(data) ? data : [];
}

export async function getComponent(id: number): Promise<ComponentDTO> {
  return request<ComponentDTO>(`${API_URL}/${id}`);
}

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

export async function addImage(id: number, image: File): Promise<ImageDTO> {
  const formData = new FormData();
  formData.append("imageFile", image);

  return request<ImageDTO>(`${API_URL}/${id}/image`, {
    method: "POST",
    body: formData,
  });
}

export async function deleteComponent(id: number): Promise<void> {
  return request<void>(`${API_URL}/${id}`, {
    method: "DELETE",
  });
}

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

export async function getComponentTypes(): Promise<string[]> {
  return request<string[]>("/api/v1/component-types");
}