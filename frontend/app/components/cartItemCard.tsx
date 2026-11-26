import { useState } from "react";
import { Button } from "react-bootstrap";
import { Dash, Plus, Trash } from "react-bootstrap-icons";
import { Link, useRevalidator } from "react-router";
import type CartItemDTO from "~/dtos/CartItemDTO";
import { removeFromCart, updateCartItem } from "~/services/cart-service";
import { useUserStore } from "~/stores/user-store";

export default function CartItemCard({ cartItem }: Readonly<{ cartItem: CartItemDTO }>) {

  const revalidator = useRevalidator();
  let { refreshLoggedUser } = useUserStore();
  const [quantity, setQuantity] = useState(cartItem.quantity);

  async function removeProductFromCart() {
    await removeFromCart(cartItem.component.id);
    await revalidator.revalidate();
    await refreshLoggedUser();
  }

  async function updateData(quantity: number) {
    try {
      await updateCartItem(cartItem.id, cartItem.component.id, quantity);
      setQuantity(quantity);
      await revalidator.revalidate();
    } catch (error) {
      setQuantity(quantity);
      throw error;
    }
  }

  return (
    <div className="cartItem-card">
      <Link to={`/components/${cartItem.component.id}`} className="cartitem-card-link">
        <h3 id={`cartItem-name-${cartItem.id}`} className="cartItem-name">{cartItem.component.name}</h3>
      </Link>
      <div className="cartItem-information">  
        <h4 id={`cartItem-brand-type-${cartItem.id}`} className="cartItem-brand-type">{cartItem.component.brand} | {cartItem.component.type}</h4>
        <h4 id={`cartItem-unit-price-${cartItem.id}`} className="cartItem-unit-price">Precio unitario: {cartItem.component.price.toFixed(2)} €/unidad</h4>
      </div>
      <div className="quatity-selector">
        <Button className="quantity-button" id={`quantity-button-minus-${cartItem.id}`} onClick={() => updateData(quantity - 1)} disabled={quantity == 1}>
          <Dash />
        </Button>
        <span id={`cartItem-quantity-value-${cartItem.id}`} className="quantity-value">{quantity}</span>
        <Button className="quantity-button" id={`quantity-button-plus-${cartItem.id}`} onClick={() => updateData(quantity + 1)}>
          <Plus />
        </Button>
      </div>
      <div className="cartItem-price">
        <h3 id={`cartItem-price-${cartItem.id}`} className="cartItem-price-text">{(cartItem.component.price * cartItem.quantity).toFixed(2)} €</h3>
      </div>
      <Button className="pcmod-danger-button" id={`delete-from-cart-button-${cartItem.id}`} onClick={() => removeProductFromCart()}>
        <Trash />
      </Button>
    </div>
  );
}