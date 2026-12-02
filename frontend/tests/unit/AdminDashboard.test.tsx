import { render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, it, expect, vi } from "vitest";
import "@testing-library/jest-dom";
import userEvent from "@testing-library/user-event";
import { createRoutesStub } from "react-router";
import AdminDashboard, { clientLoader } from "~/routes/admin-dashboard";
import { getOrders } from "~/services/orders-service";
import { deleteUser, getUsers } from "~/services/users-service";

vi.mock("~/services/orders-service", () => ({
  getOrders: vi.fn(),
}));

vi.mock("~/services/users-service", () => ({
  getUsers: vi.fn(),
  deleteUser: vi.fn(),
}));

const firstOrder = {
  id: 1,
  createdAt: "2025-01-15T10:30:00",
  userUsername: "testuser",
  shippingAddress: "sampleAddress",
  status: "FINISHED",
  totalPrice: 150,
};

const secondOrder = {
  id: 2,
  createdAt: "2025-01-16T12:30:00",
  userUsername: "testuser2",
  shippingAddress: "sampleAddress",
  status: "FINISHED",
  totalPrice: 250,
};

const firstUser = {
  id: 1,
  name: "sampleName",
  surname: "sampleSurname",
  username: "sampleUsername",
  email: "sampleEmail@example.com",
  address: "sampleAddress",
};

const secondUser = {
  id: 2,
  name: "sampleName2",
  surname: "sampleSurname2",
  username: "sampleUsername2",
  email: "sampleEmail2@example.com",
  address: "sampleAddress",
};

describe("AdminDashboardPage", () => {

  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("renders initial orders and users", async () => {

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [firstUser],
          userHasNext: false,
          purchaseItems: [firstOrder],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    await waitFor(() => {
      expect(screen.getByText("Listado de compras:")).toBeInTheDocument();
      expect(screen.getAllByText(/Pedido #1/i).length).toBeGreaterThan(0);
      expect(screen.getByText("Listado de usuarios:")).toBeInTheDocument();
      expect(screen.getAllByText(/Usuario #1/i).length).toBeGreaterThan(0);
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();
    });

  });

  it("renders an empty state when there are no orders and users", async () => {

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [],
          userHasNext: false,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    await waitFor(() => {
      expect(screen.getByText("No hay compras registradas.")).toBeInTheDocument();
      expect(screen.getByText("No hay usuarios registrados.")).toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();
    });

  });

  it("loads more orders when clicking the load more button", async () => {

    const user = userEvent.setup();

    vi.mocked(getOrders).mockResolvedValue({ items: [secondOrder], hasNext: false});

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [],
          userHasNext: false,
          purchaseItems: [firstOrder],
          purchaseHasNext: true,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    expect(await screen.findByRole("heading", { name: /Pedido #1/i })).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: /Cargar más compras/i }),);

    await waitFor(() => {
      expect(getOrders).toHaveBeenCalledTimes(1);
      expect(screen.getByRole("heading", { name: /Pedido #2/i })).toBeInTheDocument();
    });
    expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();

  });

  it("loads more users when clicking the load more button", async () => {

    const user = userEvent.setup();

    vi.mocked(getUsers).mockResolvedValue({ items: [secondUser], hasNext: false });

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [firstUser],
          userHasNext: true,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    expect(await screen.findByRole("heading", { name: /Usuario #1: sampleName sampleSurname/i })).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: /Cargar más usuarios/i }));

    await waitFor(() => {
      expect(getUsers).toHaveBeenCalledTimes(1);
      expect(screen.getByRole("heading", { name: /Usuario #2: sampleName2 sampleSurname2/i })).toBeInTheDocument();
    });
    expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();

  });

  it("shows an error when loading more orders fails", async () => {

    const user = userEvent.setup();

    vi.mocked(getOrders).mockRejectedValueOnce(new Error("Network error"));

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [],
          userHasNext: false,
          purchaseItems: [firstOrder],
          purchaseHasNext: true,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    expect(await screen.findByRole("heading", { name: /Pedido #1/i }),).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: /Cargar más compras/i }),);

    await waitFor(() => {
      expect(screen.getByRole("alert")).toHaveTextContent("Hubo un problema al cargar más compras. Por favor, pruebe de nuevo.",);
    });
    expect(getOrders).toHaveBeenCalledTimes(1);
    expect(screen.getByRole("button", { name: /Cargar más compras/i })).toBeInTheDocument();

  });

  it("shows an error when loading more users fails", async () => {

    const user = userEvent.setup();

    vi.mocked(getUsers).mockRejectedValueOnce(new Error("Network error"));

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [firstUser],
          userHasNext: true,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    expect(await screen.findByRole("heading", { name: /Usuario #1: sampleName sampleSurname/i })).toBeInTheDocument();
    await user.click(screen.getByRole("button", { name: /Cargar más usuarios/i }));

    await waitFor(() => {
      expect(screen.getByRole("alert")).toHaveTextContent("Hubo un problema al cargar más usuarios. Por favor, pruebe de nuevo.");
    });
    expect(getUsers).toHaveBeenCalledTimes(1);
    expect(screen.getByRole("button", { name: /Cargar más usuarios/i })).toBeInTheDocument();

  });

  it("clientLoader returns initial orders and users", async () => {

    vi.mocked(getOrders).mockResolvedValue({ items: [firstOrder], hasNext: false });
    vi.mocked(getUsers).mockResolvedValue({ items: [firstUser], hasNext: false });

    const result = await clientLoader({
      request: new Request("http://localhost/admin?ordersPage=0&usersPage=0"),
   } as Parameters<typeof clientLoader>[0]);

    expect(getOrders).toHaveBeenCalledTimes(1);
    expect(getUsers).toHaveBeenCalledTimes(1);
    expect(result).toEqual({ purchaseItems: [firstOrder], purchaseHasNext: false, userItems: [firstUser], userHasNext: false });

  });

  it("deletes a user when clicking the delete button", async () => {

    const user = userEvent.setup();
    let users = [firstUser];

    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: users,
          userHasNext: false,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    vi.mocked(deleteUser).mockImplementation(async () => {
      users = users.filter((user) => user.id !== firstUser.id);
    });

    await waitFor(() => {
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-delete-button")!);

    expect(await screen.findByText("¿Está seguro de que desea borrar la cuenta de @sampleUsername?")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Eliminar cuenta/ }));

    await waitFor(() => {
      expect(deleteUser).toHaveBeenCalledWith(firstUser.id);
      expect(screen.queryByText(/Usuario #1/i)).not.toBeInTheDocument();
    });

  });

  it("cancel user account deletion", async () => {
    
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [firstUser],
          userHasNext: false,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    await waitFor(() => {
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-delete-button")!);
    
    expect(await screen.findByText("¿Está seguro de que desea borrar la cuenta de @sampleUsername?")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Cancelar/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
      expect(deleteUser).not.toHaveBeenCalled();
    });

  });

  it("closes user account deletion modal with the close button", async () => {
    
    const user = userEvent.setup();
    const RouterStub = createRoutesStub([
      {
        path: "/admin",
        Component: AdminDashboard,
        loader: () => ({
          userItems: [firstUser],
          userHasNext: false,
          purchaseItems: [],
          purchaseHasNext: false,
        }),
      },
    ]);

    render(<RouterStub initialEntries={["/admin"]} />);

    await waitFor(() => {
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-delete-button")!);
    
    expect(await screen.findByText("¿Está seguro de que desea borrar la cuenta de @sampleUsername?")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Close/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
      expect(deleteUser).not.toHaveBeenCalled();
    });

  });
});