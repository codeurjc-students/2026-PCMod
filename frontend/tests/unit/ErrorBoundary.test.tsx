import { render, screen } from "@testing-library/react";
import { describe, it, expect, vi, beforeEach } from "vitest";
import "@testing-library/jest-dom";
import { createRoutesStub } from "react-router";
import { HttpError } from "~/services/http-service";
import { useUserStore } from "~/stores/user-store";
import { reqIsLogged } from "~/services/users-service";
import { ErrorBoundary } from "~/root";

vi.mock("~/services/users-service", () => ({
  reqIsLogged: vi.fn(),
}));

const userAccount = {
  id: 1,
  name: "User",
  surname: "Example",
  username: "userExample",
  address: "User address",
  email: "user@example.com",
  roles: ["REGISTERED_USER"],
};

describe("ErrorBoundary", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    useUserStore.setState({ user: null });
    vi.mocked(reqIsLogged).mockResolvedValue(null as never);
  });

  it("shows error 400 when navigating to a non-coincident page", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components/:id",
        loader: ({ params }) => {
          if (params.id === "badId") {
            throw new HttpError(400, "Bad Request");
          }
        },
        Component: () => <div>Component detail</div>,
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
        loader: () => {
          throw new HttpError(404, "Not Found");
        },
        Component: () => <div>Component detail</div>,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/99"]} />);

    expect(await screen.findByRole("heading", { name: "Error 404" })).toBeInTheDocument();

    expect(screen.getByText("No se ha encontrado la página que está buscando.")).toBeInTheDocument();
  });

  it("shows error 401 when navigating to a non-registered protected page without login", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components/create",
        loader: () => {
          throw new HttpError(401, "Unauthorized");
        },
        Component: () => <div>Create component</div>,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/create"]} />);

    expect(await screen.findByRole("heading", { name: "Error 401" })).toBeInTheDocument();

    expect(screen.getByText("Debe iniciar sesión para ver esta página.")).toBeInTheDocument();
  });

  it("shows error 403 when a logged user without admin role navigates to an admin role needed page", async () => {
    vi.mocked(reqIsLogged).mockResolvedValue(userAccount);
    useUserStore.setState({ user: userAccount });

    const RouterStub = createRoutesStub([
      {
        path: "/components/create",
        loader: () => {
          throw new HttpError(403, "Forbidden");
        },
        Component: () => <div>Create component</div>,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components/create"]} />);

    expect(await screen.findByRole("heading", { name: "Error 403" })).toBeInTheDocument();
    expect(screen.getByText("No tiene permiso para ver esta página.")).toBeInTheDocument();
  });

  it("shows error 500 when an unexpected server error occurs", async () => {
    const RouterStub = createRoutesStub([
      {
        path: "/components",
        loader: () => {
          throw new HttpError(500, "Internal Server Error");
        },
        Component: () => <div>Components list</div>,
        ErrorBoundary,
      },
    ]);

    render(<RouterStub initialEntries={["/components"]} />);

    expect(await screen.findByRole("heading", { name: "Error 500" })).toBeInTheDocument();

    expect(screen.getByText("Error inesperado del servidor.")).toBeInTheDocument();
  });
});
