
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import fetchCookie from "fetch-cookie";
import { CookieJar } from "tough-cookie";
import { createRoutesStub, Navigate } from "react-router";
import { beforeEach, afterEach, describe, it, expect, vi } from "vitest";
import "@testing-library/jest-dom";
import { ErrorBoundary } from "~/root";
import { useUserStore } from "~/stores/user-store";
import Login from "~/routes/login";
import ComponentDetail, { clientLoader as componentDetailLoader } from "~/routes/detail-component";
import ComponentsCreate, { clientLoader as componentsCreateLoader } from "~/routes/components-create";

describe("ErrorBoundaryIntegration", () => {
  beforeEach(() => {
    vi.stubGlobal("fetch", fetchCookie(globalThis.fetch, new CookieJar()));
    useUserStore.setState({ user: null, loginError: null });
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("shows error 400 when navigating to a non-coincident route", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components/:id",
        Component: ComponentDetail,
        loader: componentDetailLoader,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/badId"]} />);

    expect(await screen.findByRole("heading", { name: "Error 400" })).toBeInTheDocument();
    expect(screen.getByText("Ha fallado la petición. Por favor, revise los datos introducidos.")).toBeInTheDocument();
  });

  it("shows error 404 when navigating to a non-existent element", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components/:id",
        Component: ComponentDetail,
        loader: componentDetailLoader,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/99"]} />);

    expect(await screen.findByRole("heading", { name: "Error 404" })).toBeInTheDocument();
    expect(screen.getByText("No se ha encontrado la página que está buscando.")).toBeInTheDocument();
  });

  it("shows error 401 when navigating to a user logged in protected page without login", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components/create",
        Component: ComponentsCreate,
        loader: componentsCreateLoader,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/create"]} />);

    expect(await screen.findByRole("heading", { name: "Error 401" })).toBeInTheDocument();
    expect(screen.getByText("Debe iniciar sesión para ver esta página.")).toBeInTheDocument();
  });

  it("shows error 403 when a logged-in non-admin user navigates to an admin protected page", async () => {
    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      {
        path: "/login",
        Component: Login,
      },
      {
        path: "/",
        Component: () => <Navigate to="/components/create" replace />,
      },
      {
        path: "/components/create",
        Component: ComponentsCreate,
        loader: componentsCreateLoader,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "user@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "userpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }),);

    expect(await screen.findByRole("heading", { name: "Error 403" })).toBeInTheDocument();
    expect(screen.getByText("No tiene permiso para ver esta página.")).toBeInTheDocument();
  });
});
