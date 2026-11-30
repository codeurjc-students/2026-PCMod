import type CartDTO from "~/dtos/CartDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/cart";

export async function getCart(): Promise<CartDTO> {
  return request<CartDTO>(`${API_URL}/`);
}

export async function addToCart(componentId: number, quantity: number): Promise<void> {
  return request<void>(`${API_URL}/items/${componentId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(quantity),
  });
}

export async function removeFromCart(componentId: number): Promise<void> {
  return request<void>(`${API_URL}/items/${componentId}`, {
    method: "DELETE",
  });
}

export async function clearCart(): Promise<void> {
  return request<void>(`${API_URL}/`, {
    method: "DELETE",
  });
}

export async function updateCartItem(id: number, componentId: number, quantity: number): Promise<CartDTO> {
  return request<CartDTO>(`${API_URL}/`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      id,
      component: { id: componentId },
      quantity,
    }),
  });
}

export async function checkoutCart() {
  return request<any>(`${API_URL}/checkout`, {
    method: "POST",
  });
}