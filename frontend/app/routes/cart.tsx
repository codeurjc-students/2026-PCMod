import { getCart, clearCart, checkoutCart } from "~/services/cart-service";
import type { Route } from "./+types/cart";
import { useNavigate, useRevalidator } from "react-router";
import { ArrowLeft, Cart2, CartX, ExclamationCircleFill, Trash } from "react-bootstrap-icons";
import { Button } from "react-bootstrap";
import CartItemCard from "~/components/cartItemCard";
import { useUserStore } from "~/stores/user-store";
import { useState } from "react";

export async function clientLoader() {
  return await getCart();
}

export default function Cart({ loaderData }: Route.ComponentProps) {

  const cart = loaderData;
  const totalPrice = cart.items.reduce((total, item) => total + item.component.price * item.quantity, 0).toFixed(2);
  const navigate = useNavigate();
  const revalidator = useRevalidator();
  const [errorMessage, setErrorMessage] = useState("");
  let { refreshLoggedUser } = useUserStore();

  async function clearCartItems() {
    await clearCart();
    await revalidator.revalidate();
    await refreshLoggedUser();
  }

  async function checkout() {
    try {
      await checkoutCart();
      setErrorMessage("");
      await revalidator.revalidate();
    } catch (error) {
      console.log(error);
      setErrorMessage(
        error instanceof Error
          ? error.message
          : "Hubo un error al completar la compra. Por favor, inténtalo de nuevo.",
      );
    }
  }

  return (
      <main className="main">
        <div className="container">
          <Button className="cart-back-button" onClick={() => navigate(-1)}>
            <ArrowLeft />
            <span className="ms-2">Volver</span>
          </Button>
          <h2 id="cart-title" className="cart-title">Resumen del carro de compra:</h2>
          <h2 id="cart-total" className="cart-total">Total: {totalPrice} €</h2>
          {errorMessage && (
            <div className="error-message-text">
              <strong><ExclamationCircleFill /> Error:</strong>
              <p id="error-message" className="mb-0 mt-1">{errorMessage}</p>
            </div>
          )}
          <div className="cart-items">
            {cart.items.length > 0 ? (
              <>
                {cart.items.map((item) => (
                  <CartItemCard key={item.id} cartItem={item} />
                ))}
                <Button id="clear-cart-button" className="pcmod-danger-button" onClick={() => clearCartItems()}>
                  <Trash />
                  <span id="clear-cart-text">Vaciar carro de compra</span>
                </Button>
                <Button id="go-to-payment-button" className="go-to-payment-button" onClick={() => checkout()}>
                  <Cart2 />
                  <span id="go-to-payment" className="go-to-payment">Finalizar compra</span>
                </Button>
              </>
            ) : (
              <div className="empty-cart-state">
                <CartX />
                <h4 id="empty-cart" className="empty-cart">
                  No ha añadido productos al carro de compra todavía.
                </h4>
              </div>
            )}
          </div>
        </div>
      </main>
  );

}