import { render, screen, waitFor, within } from "@testing-library/react";
import fetchCookie from "fetch-cookie";
import { CookieJar } from "tough-cookie";
import { describe, it, expect, vi, afterEach, beforeEach } from "vitest";
import "@testing-library/jest-dom";
import userEvent from "@testing-library/user-event";
import { createRoutesStub, Navigate } from "react-router";
import AdminDashboard, { clientLoader } from "~/routes/admin-dashboard";
import Login from "~/routes/login";
import { register } from "~/services/users-service";

describe("AdminDashboardIntegration", () => {

  beforeEach(() => {
    vi.stubGlobal("fetch", fetchCookie(globalThis.fetch, new CookieJar()));
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    vi.restoreAllMocks();
  });

  it("renders initial orders and users", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("Listado de compras:")).toBeInTheDocument();
    });

    expect(screen.getByText("Listado de compras:")).toBeInTheDocument();
    expect(screen.getAllByText(/Cliente:/i).length).toBeGreaterThan(0);
    expect(screen.getByText("Listado de usuarios:")).toBeInTheDocument();
    expect(screen.getAllByText(/Usuario #/i).length).toBeGreaterThan(0);
    expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();

    expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();
    expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();
  });

  it("renders an empty state when there are no orders and users", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, 
        loader: () => ({ 
          userItems: [], 
          userHasNext: false, 
          purchaseItems: [], 
          purchaseHasNext: false 
        }) 
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    await waitFor(() => {
      expect(screen.getByText("No hay compras registradas.")).toBeInTheDocument();
      expect(screen.getByText("No hay usuarios registrados.")).toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();
      expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();
    });
  });

  it("loads more orders when clicking the load more button", async () => {

    const user = userEvent.setup();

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

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard,
        loader: () => ({
          userItems: [],
          userHasNext: false,
          purchaseItems: [firstOrder],
          purchaseHasNext: true
        })
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Pedido #1/i })).toBeInTheDocument();

    const fetchSpy = vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          content: [secondOrder],
          last: true
        }),
        {
          status: 200,
          headers: {
            "Content-Type": "application/json"
          }
        }
      )
    );

    await user.click(screen.getByRole("button", { name: /Cargar más compras/i }));

    expect(await screen.findByRole("heading", { name: /Pedido #2/i })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: /Cargar más compras/i })).not.toBeInTheDocument();
    expect(fetchSpy).toHaveBeenCalledTimes(1);

  });

  it("loads more users when clicking the load more button", async () => {

    const user = userEvent.setup();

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

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, 
        loader: () => ({ 
          userItems: [firstUser], 
          userHasNext: true, 
          purchaseItems: [], 
          purchaseHasNext: false 
        }) 
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1: sampleName sampleSurname/i })).toBeInTheDocument();
    
    const fetchSpy = vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          content: [secondUser],
          last: true
        }),
        {
          status: 200,
          headers: {
            "Content-Type": "application/json"
          }
        }
      )
    );

    await user.click(screen.getByRole("button", { name: /Cargar más usuarios/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #2: sampleName2 sampleSurname2/i })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: /Cargar más usuarios/i })).not.toBeInTheDocument();
    expect(fetchSpy).toHaveBeenCalledTimes(1);
  });

  it("shows an error when loading more orders fails", async () => {

    const user = userEvent.setup();

    const firstOrder = {
      id: 1,
      createdAt: "2025-01-15T10:30:00",
      userUsername: "testuser",
      shippingAddress: "sampleAddress",
      status: "FINISHED",
      totalPrice: 150,
    };

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, 
        loader: () => ({ 
          userItems: [], 
          userHasNext: false, 
          purchaseItems: [firstOrder], 
          purchaseHasNext: true 
        }) 
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Pedido #1/i })).toBeInTheDocument();

    const fetchSpy = vi.spyOn(globalThis, "fetch").mockRejectedValueOnce(new Error("Network error"));

    await user.click(await screen.findByRole("button", { name: /Cargar más compras/i }));

    await waitFor(() => {
      expect(screen.getByRole("alert")).toHaveTextContent("Hubo un problema al cargar más compras. Por favor, pruebe de nuevo.");
    });

    expect(screen.getByRole("button", { name: /Cargar más compras/i })).toBeInTheDocument();
    expect(fetchSpy).toHaveBeenCalledTimes(1);
  });

  it("shows an error when loading more users fails", async () => {

    const user = userEvent.setup();

    const firstUser = {
      id: 1,
      name: "sampleName",
      surname: "sampleSurname",
      username: "sampleUsername",
      email: "sampleEmail@example.com",
      address: "sampleAddress",
    };

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, 
        loader: () => ({ 
          userItems: [firstUser], 
          userHasNext: true, 
          purchaseItems: [], 
          purchaseHasNext: false 
        }) 
      },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1/i })).toBeInTheDocument();

    const fetchSpy = vi.spyOn(globalThis, "fetch").mockRejectedValueOnce(new Error("Network error"));

    await user.click(await screen.findByRole("button", { name: /Cargar más usuarios/i }));

    await waitFor(() => {
      expect(screen.getByRole("alert")).toHaveTextContent("Hubo un problema al cargar más usuarios. Por favor, pruebe de nuevo.");
    });

    expect(screen.getByRole("button", { name: /Cargar más usuarios/i })).toBeInTheDocument();
    expect(fetchSpy).toHaveBeenCalledTimes(1);
  });

  it("deletes a user when clicking the delete button", async () => {

    const user = userEvent.setup();

    const newUser = {
      name: "delete_name",
      surname: "delete_surname",
      username: "delete_username",
      address: "c/delete_test 1",
      email: "usertodelete@example.com",
      password: "Delete_Pass1",
    };

    await register(newUser.name, newUser.surname, newUser.username, newUser.address, newUser.email, newUser.password);

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    const usernameElement = await screen.findByText(new RegExp(newUser.username, "i"));
    const userCard = usernameElement.closest<HTMLElement>(".user-card");
    if (!userCard) {
      throw new Error(`No se encontró .user-card para ${newUser.username}`);
    }
    await user.click(
      within(userCard).getByRole("button", {
        name: new RegExp(`delete-user`, "i"),
      })
    );

    expect(await screen.findByText(`¿Está seguro de que desea borrar la cuenta de @${newUser.username}?`)).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Eliminar cuenta/ }));

    await waitFor(() => {
      expect(screen.queryByText(new RegExp(newUser.username, "i"))).not.toBeInTheDocument();
    });

  });

  it("cancel user account deletion", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-delete-button")!);

    expect(await screen.findByText("¿Está seguro de que desea borrar la cuenta de @user_example?")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Cancelar/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
    });

  });

  it("closes user account deletion modal with the close button", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-delete-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-delete-button")!);

    expect(await screen.findByText("¿Está seguro de que desea borrar la cuenta de @user_example?")).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Cancelar/ })).toBeInTheDocument();
    expect(await screen.findByRole("button", { name: /Eliminar cuenta/ })).toBeInTheDocument();

    await user.click(await screen.findByRole("button", { name: /Close/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1/i)).toBeInTheDocument();
    });

  });

  it("updates user with valid credentials as admin", async () => {

    const user = userEvent.setup();

    const newUser = {
      name: "updateAsAdmin_name",
      surname: "updateAsAdmin_surname",
      username: "updateAsAdmin_username",
      address: "c/updateAsAdmin_test 1",
      email: "userUpdateAsAdmin@example.com",
      password: "UpdateAsAdmin_Pass1",
    };

    await register(newUser.name, newUser.surname, newUser.username, newUser.address, newUser.email, newUser.password);

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    const file = new File(["dummy content"], "user.jpg", { type: "image/jpeg" });

    const usernameElement = await screen.findByText(new RegExp(newUser.username, "i"));
    const userCard = usernameElement.closest<HTMLElement>(".user-card");
    if (!userCard) {
      throw new Error(`No se encontró .user-card para ${newUser.username}`);
    }
    await user.click(
      within(userCard).getByRole("button", {
        name: new RegExp(`update-user`, "i"),
      })
    );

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

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    await waitFor(() => {
      expect(screen.getByText(/updatedAsAdmin_name/i)).toBeInTheDocument();
      expect(screen.getByText(/updatedAsAdmin_surname/i)).toBeInTheDocument();
      expect(screen.getByText(/updatedAsAdmin_username/i)).toBeInTheDocument();
      expect(screen.getByText(/c\/updatedAsAdmin_test 1/i)).toBeInTheDocument();
      expect(screen.getByText(/userUpdatedAsAdmin@example\.com/i)).toBeInTheDocument();
    });

  });

  it("updates with void credentials as admin", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));
   
    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    await user.clear(screen.getByLabelText("Nombre:"));
    await user.clear(screen.getByLabelText("Apellido:"));
    await user.clear(screen.getByLabelText("Nombre de usuario:"));
    await user.clear(screen.getByLabelText("Dirección:"));
    await user.clear(screen.getByLabelText("Correo electrónico:"));

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    expect(screen.getByText("Por favor, ingrese un nombre válido.")).toBeInTheDocument();
    expect(screen.getByText("Por favor, ingrese un apellido válido.")).toBeInTheDocument();
    expect(screen.getByText("Por favor, ingrese un nombre de usuario válido.")).toBeInTheDocument();
    expect(screen.getByText("Por favor, ingrese una dirección válida.")).toBeInTheDocument();
    expect(screen.getByText("Por favor, ingrese un correo electrónico válido.")).toBeInTheDocument();

  });

  it("updates with existing credentials", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    await user.clear(screen.getByLabelText("Nombre de usuario:"));
    await user.type(screen.getByLabelText("Nombre de usuario:"), "admin_example");
    await user.clear(screen.getByLabelText("Correo electrónico:"));
    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    await waitFor(() => {
      expect(screen.getByText(/El nombre de usuario ya existe\./)).toBeInTheDocument();
      expect(screen.getByText(/El email ya existe\./)).toBeInTheDocument();
    });

  });

  it("updates with invalid format credentials", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    await user.clear(screen.getByLabelText("Correo electrónico:"));
    await user.type(screen.getByLabelText("Correo electrónico:"), "sample@example");

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    await waitFor(() => {
      expect(screen.getByText(/El formato del email no es válido/)).toBeInTheDocument();
    });

  });

  it("updates with invalid image format", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    const file = new File(["dummy image"], "user.txt", { type: "text/plain" });
    await user.upload(screen.getByLabelText("Imagen de perfil:"), file);

    const updateButton = await screen.findByRole("button", { name: /Guardar cambios/i });
    await user.click(updateButton);

    await waitFor(() => {
      expect(screen.getByText("Por favor, seleccione un archivo de imagen válido.")).toBeInTheDocument();
    });

  });

  it("cancel user account update", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    await user.click(await screen.findByRole("button", { name: /Cancelar/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1:/i)).toBeInTheDocument();
    });

  });

  it("closes user account update modal with the close button", async () => {

    const user = userEvent.setup();

    const RouterStub = createRoutesStub([
      { path: "/login", Component: Login },
      { path: "/", Component: () => <Navigate to="/admin" replace /> },
      { path: "/admin", Component: AdminDashboard, loader: clientLoader },
    ]);

    render(<RouterStub initialEntries={["/login"]} />);

    await user.type(screen.getByLabelText("Correo electrónico:"), "admin@example.com");
    await user.type(screen.getByLabelText("Contraseña:"), "adminpass");
    await user.click(screen.getByRole("button", { name: /Iniciar sesión/i }));

    expect(await screen.findByRole("heading", { name: /Usuario #1:/i })).toBeInTheDocument();
    await waitFor(() => {
      expect(document.getElementById("user-1-update-button")).toBeInTheDocument();
    });
    await user.click(document.getElementById("user-1-update-button")!);

    await user.click(await screen.findByRole("button", { name: /Close/ }));

    await waitFor(() => {
      expect(screen.getByText(/Usuario #1:/i)).toBeInTheDocument();
    });

  });

});