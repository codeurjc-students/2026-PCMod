import type CartDTO from "~/dtos/CartDTO";

const API_URL = "/api/v1/cart";

function getBaseUrl(): string {
  const baseUrl = typeof window !== "undefined" && window.location.origin
    ? window.location.origin
    : "https://localhost:443";
  return baseUrl;
}

export async function getCart(): Promise<CartDTO> {

  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/`, baseUrl);

  const res = await fetch(url.toString());

  if (!res.ok) {
    throw new Error("Hubo un error al cargar el carrito.");
  }

  return await res.json();
}

export async function addToCart(componentId: number, quantity: number): Promise<void> {

  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/items/${componentId}`, baseUrl);

  const res = await fetch(url.toString(), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(quantity),
  });

  if (!res.ok) {
    throw new Error("Hubo un error al añadir el producto al carrito.");
  }

  return await res.json();
}

export async function removeFromCart(componentId: number): Promise<void> {

  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/items/${componentId}`, baseUrl);

  const res = await fetch(url.toString(), {
    method: "DELETE",
  });

  if (!res.ok) {
    throw new Error("Hubo un error al eliminar el producto del carrito.");
  }

  return await res.json();
}


export async function clearCart(): Promise<void> {

  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/`, baseUrl);

  const res = await fetch(url.toString(), {
    method: "DELETE",
  });

  if (!res.ok) {
    throw new Error("Hubo un error al eliminar los productos del carrito.");
  }

  return await res.json();
}

export async function updateCartItem(id: number, componentId: number, quantity: number): Promise<CartDTO>{
  
  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/`, baseUrl);

  const res = await fetch(url.toString(), {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      id,
      component: { id: componentId },
      quantity
    })
  });

  if (!res.ok) {
    throw new Error("Hubo un error al actualizar los productos del carrito.");
  }

  return await res.json();
}

export async function checkoutCart() {
  
  const baseUrl = getBaseUrl();

  const url = new URL(`${API_URL}/checkout`, baseUrl);

  const res = await fetch(url.toString(), {
    method: "POST",
  });

  if (!res.ok) {
    let message: string | undefined;

    try {
      const error = await res.json();
      message = typeof error.message === "string" ? error.message : undefined;
    } catch {
      message = undefined;
    }

    throw new Error(message ?? "Hubo un error al finalizar la compra.");
  }

  return await res.json();
}