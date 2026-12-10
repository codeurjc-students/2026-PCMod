import type CartDTO from "~/dtos/CartDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/cart";

/**
 * Retrieves the current shopping cart for the authenticated user from `/api/v1/cart/`.
 *
 * @returns Promise resolving to the user's {@link CartDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getCart(): Promise<CartDTO> {
  return request<CartDTO>(`${API_URL}/`);
}

/**
 * Adds a quantity of a component to the user's cart via `POST /api/v1/cart/items/{componentId}`.
 *
 * @param componentId Identifier of the component to add.
 * @param quantity Quantity of units to add, sent as a JSON number body.
 * @returns Promise that resolves when the item is added.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function addToCart(componentId: number, quantity: number): Promise<void> {
  return request<void>(`${API_URL}/items/${componentId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(quantity),
  });
}

/**
 * Removes an item for the specified component from the user's cart via `DELETE /api/v1/cart/items/{componentId}`.
 *
 * @param componentId Identifier of the component whose cart item should be removed.
 * @returns Promise that resolves when the item is removed.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function removeFromCart(componentId: number): Promise<void> {
  return request<void>(`${API_URL}/items/${componentId}`, {
    method: "DELETE",
  });
}

/**
 * Removes all items from the user's cart via `DELETE /api/v1/cart/`.
 *
 * @returns Promise that resolves when the cart is cleared.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function clearCart(): Promise<void> {
  return request<void>(`${API_URL}/`, {
    method: "DELETE",
  });
}

/**
 * Updates an existing cart item via `PUT /api/v1/cart/` with `{ id, component: { id: componentId }, quantity }`.
 *
 * @param id Identifier of the cart item to update.
 * @param componentId Identifier of the associated component.
 * @param quantity Updated quantity for the item.
 * @returns Promise resolving to the updated {@link CartDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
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

/**
 * Checks out the user's current cart via `POST /api/v1/cart/checkout` to create an order.
 *
 * @returns Promise resolving to the parsed checkout response payload, or `undefined` if empty.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function checkoutCart() {
  return request<any>(`${API_URL}/checkout`, {
    method: "POST",
  });
}