
import { render, waitFor, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import fetchCookie from "fetch-cookie";
import { createRoutesStub, Navigate } from "react-router";
import { CookieJar } from "tough-cookie";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import "@testing-library/jest-dom";
import Cart, { clientLoader } from "~/routes/cart";
import Login from "~/routes/login";
import { addToCart, clearCart } from "~/services/cart-service";
import { useUserStore } from "~/stores/user-store";
import Profile, { clientLoader as userClientLoader} from "~/routes/profile";

function getCartItemId (componentName: string) {
  const element = screen.getByText(componentName);
  const id = element.getAttribute("id");

  if (!id) {
    throw new Error(`No se encontró el ID del componente: ${componentName}`);
  }

  return id.replace("cartItem-name-", "");
};

async function prepareCart(componentId: number, quantity: number) {
  await clearCart();
  await addToCart(componentId, quantity);
}

describe("CartIntegration", () => {

  beforeEach(() => {
    vi.stubGlobal("fetch", fetchCookie(globalThis.fetch, new CookieJar()));
    useUserStore.setState({ user: null, loginError: null });
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("renders the cart page with products", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/cart" replace /> },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
      expect(screen.getByText(/Total: \d+\.\d+ €/)).toBeInTheDocument();
      expect(screen.getByText("Seagate BarraCuda 3.5")).toBeInTheDocument();
      expect(screen.getByText("Seagate | STORAGE")).toBeInTheDocument();
      expect(screen.getByText("Precio unitario: 121.99 €/unidad")).toBeInTheDocument();
      expect(screen.getByText("121.99 €")).toBeInTheDocument();
      expect(screen.getByRole("button", { name: /Finalizar compra/i })).toBeInTheDocument();
      expect(screen.getByRole("button", { name: /Vaciar carro de compra/i })).toBeInTheDocument();
      expect(screen.queryByText("No ha añadido productos al carro de compra todavía.")).not.toBeInTheDocument();
    });

    const productId = getCartItemId("Seagate BarraCuda 3.5");
    expect(document.getElementById(`quantity-button-minus-${productId}`)).toBeInTheDocument();
    expect(document.getElementById(`quantity-button-plus-${productId}`)).toBeInTheDocument();
  });

  it("renders the cart page without products", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/cart" replace /> },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.queryByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });
  });

  it("removes a product from the cart", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/cart" replace /> },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });

    const productId = getCartItemId("Seagate BarraCuda 3.5");
    await user.click(document.getElementById(`delete-from-cart-button-${productId}`)!);

    await waitFor(() => {
      expect(screen.queryByText("Seagate BarraCuda 3.5")).not.toBeInTheDocument();
    });
  });

  it("clears the cart", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/cart" replace /> },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });
    
    await user.click(screen.getByRole("button", { name: /Vaciar carro de compra/i }));

    await waitFor(() => {
      expect(screen.getByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });
  });

  it("updates a product from the cart (multiple units)", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      {
        path: "/",
        loader: () => addToCart(10, 1),
        Component: () => <Navigate to="/cart" replace />,
      },
      { path: "/login", Component: Login },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });

    const productId = getCartItemId("Seagate BarraCuda 3.5");
    expect(document.getElementById(`cartItem-quantity-value-${productId}`)!.textContent).toBe("1");
    expect(document.getElementById(`cartItem-price-${productId}`)!.textContent).toBe("121.99 €");
    expect(document.getElementById(`quantity-button-minus-${productId}`)).toBeInTheDocument();
    expect(document.getElementById(`quantity-button-plus-${productId}`)).toBeInTheDocument();

    await user.click(document.getElementById(`quantity-button-plus-${productId}`)!);

    await waitFor(() => {
      expect(document.getElementById(`cartItem-quantity-value-${productId}`)!.textContent).toBe("2");
      expect(document.getElementById(`cartItem-price-${productId}`)!.textContent).toBe("243.98 €");
    });
  });

  it("updates a product from the cart (one unit)", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      {
        path: "/",
        loader: () => addToCart(3, 2),
        Component: () => <Navigate to="/cart" replace />,
      },
      { path: "/login", Component: Login },
      { path: "/cart", Component: Cart, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });

    const productId = getCartItemId("Kingston NV3");

    expect(document.getElementById(`cartItem-quantity-value-${productId}`)!.textContent).toBe("2");
    expect(document.getElementById(`cartItem-price-${productId}`)!.textContent).toBe("299.90 €");
    expect(document.getElementById(`quantity-button-minus-${productId}`)).toBeInTheDocument();
    expect(document.getElementById(`quantity-button-plus-${productId}`)).toBeInTheDocument();

    await user.click(document.getElementById(`quantity-button-minus-${productId}`)!);

    await waitFor(() => {
      expect(document.getElementById(`cartItem-quantity-value-${productId}`)!.textContent).toBe("1");
      expect(document.getElementById(`cartItem-price-${productId}`)!.textContent).toBe("149.95 €");
    });
  });

  it("completes a purchase", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      {
        path: "/",
        loader: () => prepareCart(6, 1),
        Component: () => <Navigate to="/cart" replace />,
      },
      { path: "/cart", Component: Cart, loader: clientLoader },
      { path: "/me", Component: Profile, loader: userClientLoader}
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(async () => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });

    await user.click(screen.getByRole("button", { name: /Finalizar compra/i }));

    await waitFor(() => {
      expect(screen.queryByText("Asus TUF GAMING B550M-PLUS WIFI II")).not.toBeInTheDocument();
      expect(screen.getByText("No ha añadido productos al carro de compra todavía.")).toBeInTheDocument();
    });

    render(<RouterStub initialEntries={["/me"]} />);

    await waitFor(() => {
      expect(screen.getByText(/Pedido #3-/)).toBeInTheDocument();
    });

  });

  it("shows an error when attempting a purchase with insufficient stock", async () => {
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      {
        path: "/",
        loader: () => prepareCart(6, 99),
        Component: () => <Navigate to="/cart" replace />,
      },
      { path: "/cart", Component: Cart, loader: clientLoader }
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));
    
    await waitFor(async () => {
      expect(screen.getByText("Resumen del carro de compra:")).toBeInTheDocument();
    });

    await user.click(screen.getByRole("button", { name: /Finalizar compra/i }));

    await waitFor(() => {
      expect(screen.getByText(/No hay stock suficiente de los siguientes productos:/i)).toBeInTheDocument();
      expect(screen.getByText(/• Asus TUF GAMING B550M-PLUS WIFI II/i)).toBeInTheDocument();
      expect(screen.queryByText("No ha añadido productos al carro de compra todavía.")).not.toBeInTheDocument();
    });

  });

});
