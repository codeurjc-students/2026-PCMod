import { render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, it, expect, vi } from "vitest";
import "@testing-library/jest-dom";
import userEvent from "@testing-library/user-event";
import { createRoutesStub } from "react-router";
import AdminDashboard, { clientLoader } from "~/routes/admin-dashboard";
import { getOrders } from "~/services/orders-service";
import { deleteUser, getUsers, addImage, updateUser } from "~/services/users-service";

vi.mock("~/services/orders-service", () => ({
  getOrders: vi.fn(),
}));

vi.mock("~/services/users-service", () => ({
  getUsers: vi.fn(),
  deleteUser: vi.fn(),
  updateUser: vi.fn(),
  addImage: vi.fn(),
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

  it("updates user with valid credentials as admin", async () => {

    const user = userEvent.setup();

    let users = [firstUser];

    const updatedUser = {
      ...firstUser,
      name: "updatedAsAdmin_name",
      surname: "updatedAsAdmin_surname",
      username: "updatedAsAdmin_username",
      address: "c/updatedAsAdmin_test 1",
      email: "userUpdatedAsAdmin@example.com",
    };

    vi.mocked(updateUser).mockImplementation(async () => {
      users = users.map((user) => user.id === firstUser.id ? updatedUser : user);
      return updatedUser;
    });

    vi.mocked(addImage).mockResolvedValue({} as Awaited<ReturnType<typeof addImage>>);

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

    const file = new File(["dummy content"], "user.jpg", { type: "image/jpeg" });
    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.clear(screen.getByLabelText("Nombre:"));
    await user.type(screen.getByLabelText("Nombre:"), "updatedAsAdmin_name");
    await user.clear(screen.getByLabelText("Apellido:"));
    await user.type(screen.getByLabelText("Apellido:"), "updatedAsAdmin_surname");
    await user.clear(screen.getByLabelText("Nombre de usuario:"));
    await user.type(screen.getByLabelText("Nombre de usuario:"), "updatedAsAdmin_username");
    await user.clear(screen.getByLabelText("Dirección:"));
    await user.type(screen.getByLabelText("Dirección:"), "c/updatedAsAdmin_test 1");
    await user.clear(screen.getByLabelText("Correo electrónico:"));
    await user.type(screen.getByLabelText("Correo electrónico:"), "userUpdatedAsAdmin@example.com");
    await user.upload(screen.getByLabelText("Imagen de perfil:"), file);

    await user.click(await screen.findByRole("button", { name: /Guardar cambios/i }));

    await waitFor(() => {
      expect(updateUser).toHaveBeenCalledTimes(1);

      expect(screen.getByRole("heading", {
        name: /Usuario #1: updatedAsAdmin_name updatedAsAdmin_surname/i,
      })).toBeInTheDocument();
      expect(screen.getByText(/updatedAsAdmin_username/)).toBeInTheDocument();
      expect(screen.getByText(/c\/updatedAsAdmin_test 1/)).toBeInTheDocument();
      expect(screen.getByText(/userUpdatedAsAdmin@example.com/)).toBeInTheDocument();
    });

  });

  it("updates with void credentials as admin", async () => {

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

    await user.click(await screen.findByRole("button", { name: /update-user/i, }));

    await user.clear(screen.getByLabelText("Nombre:"));
    await user.clear(screen.getByLabelText("Apellido:"));
    await user.clear(screen.getByLabelText("Nombre de usuario:"));
    await user.clear(screen.getByLabelText("Dirección:"));
    await user.clear(screen.getByLabelText("Correo electrónico:"));

    await user.click(await screen.findByRole("button", { name: /Guardar cambios/i }));

    await waitFor(() => {
      expect(updateUser).not.toHaveBeenCalled();

      expect(screen.getByText("Por favor, ingrese un nombre válido.")).toBeInTheDocument();
      expect(screen.getByText("Por favor, ingrese un apellido válido.")).toBeInTheDocument();
      expect(screen.getByText("Por favor, ingrese un nombre de usuario válido.")).toBeInTheDocument();
      expect(screen.getByText("Por favor, ingrese una dirección válida.")).toBeInTheDocument();
      expect(screen.getByText("Por favor, ingrese un correo electrónico válido.")).toBeInTheDocument();
    });

  });

  it("updates with existing credentials", async () => {

    const user = userEvent.setup();

    vi.mocked(updateUser).mockRejectedValue(new Error("Validación fallida:\n• El nombre de usuario ya existe.\n• El email ya existe."));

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

    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.clear(screen.getByLabelText("Nombre de usuario:"));
    await user.type(screen.getByLabelText("Nombre de usuario:"), "admin_example");
    await user.clear(screen.getByLabelText("Correo electrónico:"));
    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");

    await user.click(await screen.findByRole("button", { name: /Guardar cambios/i }));

    await waitFor(() => {
      expect(updateUser).toHaveBeenCalledTimes(1);
      expect(screen.getByText(/El nombre de usuario ya existe\./)).toBeInTheDocument();
      expect(screen.getByText(/El email ya existe\./)).toBeInTheDocument();
    });

  });

  it("updates with invalid format credentials", async () => {

    const user = userEvent.setup();

    vi.mocked(updateUser).mockRejectedValue(new Error("Validación fallida:\n• El formato del email no es válido. Debe seguir el formato: ejemplo@dominio.com."));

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

    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.clear(screen.getByLabelText("Correo electrónico:"));
    await user.type(screen.getByLabelText("Correo electrónico:"), "sample@example");

    await user.click(await screen.findByRole("button", { name: /Guardar cambios/i }));

    await waitFor(() => {
      expect(updateUser).toHaveBeenCalledTimes(1);
      expect(screen.getByText(/El formato del email no es válido/)).toBeInTheDocument();
    });

  });

  it("updates with invalid image format", async () => {

    const user = userEvent.setup();

    const file = new File(["dummy image"], "user.txt", { type: "text/plain" });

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

    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.upload(screen.getByLabelText("Imagen de perfil:"), file);

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    await waitFor(() => {
      expect(addImage).not.toHaveBeenCalled();
      expect(screen.getByText("Por favor, seleccione un archivo de imagen válido.")).toBeInTheDocument();
    });

  });

  it("cancel user account update", async () => {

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

    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.click(await screen.findByRole("button", { name: /Cancelar/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
      expect(updateUser).not.toHaveBeenCalled();
    });

  });

  it("closes user account update modal with the close button", async () => {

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

    await user.click(await screen.findByRole("button", { name: /update-user/i }));

    await user.click(await screen.findByRole("button", { name: /Close/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
      expect(updateUser).not.toHaveBeenCalled();
    });

  });

});