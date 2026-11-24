import { render, screen, waitFor } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import "@testing-library/jest-dom";
import { createRoutesStub } from "react-router";
import { useUserStore } from "~/stores/user-store";
import Cart, { clientLoader } from "~/routes/cart";
import { clearCart, getCart, removeFromCart } from "~/services/cart-service";
import userEvent from "@testing-library/user-event";
import { reqIsLogged } from "~/services/users-service";

const component1 = {
  id: 1,
  name: "Seagate BarraCuda 3.5",
  description: "Disco duro interno de 3.5 pulgadas con capacidad de almacenamiento de 1TB y velocidad de rotación de 7200 RPM.",
  type: "STORAGE",
  brand: "Seagate",
  price: 121.99,
  stock: 10
};

const userWithNoCartProductsAccount = {
  id: 1,
  name: "User",
  surname: "NoCartProducts",
  username: "user_example_nocartproducts",
  address: "User address",
  email: "userNoCartProducts@example.com",
  roles: ["REGISTERED_USER"],
  cart: {
    id: 1,
    items: []
  },
  orders:[]
};

const userWithCartProductsAccount = {
  id: 2,
  name: "User",
  surname: "WithCartProducts",
  username: "user_example_withcartproducts",
  address: "User Address WithCartProducts",
  email: "userWithCartProducts@example.com",
  roles: ["REGISTERED_USER"],
  cart: {
    id: 1,
    items: [{ id: 2, component: component1, quantity: 1 }]
  },
  orders:[]
};

vi.mock("~/services/cart-service", () => ({
  getCart: vi.fn(),
  clearCart: vi.fn(),
  removeFromCart: vi.fn(),
}));

vi.mock("~/services/users-service", () => ({
  reqIsLogged: vi.fn()
}));

describe("Cart", () => {

  beforeEach(() => {
    vi.clearAllMocks();
    useUserStore.setState({ user: null });
  });

  it("renders the cart page without products", async () => {

    const RouterStub = createRoutesStub([
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    vi.mocked(getCart).mockResolvedValueOnce({ id: 1, items: [] });

    render(<RouterStub initialEntries={["/cart"]} />);

    await waitFor(() => {
      expect(screen.getByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });

  });

  it("renders the cart page with products", async () => {

    const RouterStub = createRoutesStub([
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);
    
    vi.mocked(getCart).mockResolvedValueOnce({ id: 1, items: [{ id: 2, component: component1, quantity: 1 }] });

    render(<RouterStub initialEntries={["/cart"]} />);

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
      expect(screen.getByText("Total: 121.99 €")).toBeInTheDocument();
      expect(screen.getByText("Seagate BarraCuda 3.5")).toBeInTheDocument();
      expect(screen.getByText("Seagate | STORAGE")).toBeInTheDocument();
      expect(screen.getByText("Precio unitario: 121.99 €/unidad")).toBeInTheDocument();
      expect(screen.getByText("121.99 €")).toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Finalizar compra/i })).toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Vaciar carro de compra/i })).toBeInTheDocument();
      expect(screen.queryByText("No ha añadido productos al carro de compra todavía.")).not.toBeInTheDocument();
    });

  });

  it("clears the cart", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    vi.mocked(getCart)
      .mockResolvedValueOnce({ id: 1, items: [{ id: 2, component: component1, quantity: 1 }] })
      .mockResolvedValueOnce({ id: 1, items: [] });
    vi.mocked(clearCart).mockResolvedValue();
    vi.mocked(reqIsLogged).mockResolvedValue(userWithCartProductsAccount);
    useUserStore.setState({ user: userWithCartProductsAccount });

    render(<RouterStub initialEntries={["/cart"]} />);

    await user.click(await screen.findByRole("button", { name: /Vaciar carro de compra/i }));

    await waitFor(() => {
      expect(clearCart).toHaveBeenCalledOnce();
      expect(screen.getByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });
  });

  it("removes a product from the cart", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    vi.mocked(getCart)
      .mockResolvedValueOnce({ id: 1, items: [{ id: 2, component: component1, quantity: 1 }] })
      .mockResolvedValueOnce({ id: 1, items: [] });
    vi.mocked(removeFromCart).mockResolvedValue();
    vi.mocked(reqIsLogged).mockResolvedValue(userWithCartProductsAccount);
    useUserStore.setState({ user: userWithCartProductsAccount });

    render(<RouterStub initialEntries={["/cart"]} />);

    await screen.findByText(component1.name);
    const removeButton = await waitFor(() =>
      document.getElementById("delete-from-cart-button-2")
    );
    await user.click(removeButton!);
    
    await waitFor(() => {
      expect(removeFromCart).toHaveBeenCalledWith(component1.id);
      expect(screen.getByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });
  });

});