import { useEffect, useState } from "react";
import type { Route } from "./+types/profile";
import { addImage, deleteUser, getUser, updateUser } from "~/services/users-service";
import type UserDTO from "~/dtos/UserDTO";
import { CartX, Trash, Cart, ArrowLeft, PencilSquare, ExclamationCircleFill } from "react-bootstrap-icons";
import { Button, Image, Modal } from "react-bootstrap";
import { useNavigate } from "react-router";
import { useUserStore } from "~/stores/user-store";
import OrderCard from "~/components/orderCard";
import UserForm from "~/components/userForm";
import { useUserForm } from "~/hooks/use-user-form";
import type { UserFormValues } from "~/utils/user-form-utils";

const API_URL = "/api/v1/users";

export async function clientLoader() {
  return await getUser();
}

export default function Profile({ loaderData }: Route.ComponentProps) {
  const { logoutUser, updateLastImageChange } = useUserStore();
  const lastImageChange = useUserStore((state) => state.lastImageChange);

  const navigate = useNavigate();

  const [profile, setProfile] = useState<UserDTO>(loaderData);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [imagePreview, setImagePreview] = useState<string | null>(null);

  const initialState: UserFormValues = {
    name: profile.name ?? "",
    surname: profile.surname ?? "",
    username: profile.username ?? "",
    address: profile.address ?? "",
    email: profile.email ?? "",
    password: "",
  };

  useEffect(() => {
    return () => {
      if (imagePreview) {
        URL.revokeObjectURL(imagePreview);
      }
    };
  }, [imagePreview]);

  const handleImageChange = (file: File | null) => {
    if (file) {
      setImagePreview(URL.createObjectURL(file));
    } else {
      setImagePreview(null);
    }
  };

  const handleCancelEdit = () => {
    setImagePreview(null);
    setIsEditing(false);
  };

  const form = useUserForm({
    initialState,
    submitAction: async (values, image) => {
      const updatedUser = await updateUser(profile.id, values.name, values.surname, values.username, values.address, values.email, values.password);

      if (image && image.size > 0) {
        await addImage(updatedUser.id, image);
        updateLastImageChange();
      }

      setProfile(updatedUser);
      setImagePreview(null);
      setIsEditing(false);
    },
    defaultErrorMessage: "Hubo un error al completar la actualización. Por favor, inténtalo de nuevo.",
  });

  async function handleDeleteAccount() {
    try {
      await deleteUser(profile.id);
      await logoutUser();
      await navigate("/");
    } catch (error) {
      console.error(error);
    }
  }

  return (
    <>
      <main className="main">
        <div className="container">
          <div className="profile-data">

            {form.errorMessage && (
              <div className="error-message-text">
                <strong><ExclamationCircleFill /> Error:</strong>
                <p id="error-message" className="mb-0 mt-1">{form.errorMessage}</p>
              </div>
            )}

            <Image
              src={ imagePreview || `${API_URL}/${profile.id}/image?v=${lastImageChange}` }
              width="100"
              height="100"
              alt="UserImage"
              className="rounded-circle"
            />

            {isEditing ? (
              <UserForm
                user={profile}
                showPassword
                onSubmit={form.handleSubmit}
                onCancel={handleCancelEdit}
                onImageChange={handleImageChange}
                isPending={form.isPending}
                wasValidated={form.wasValidated}
                formRef={form.formRef}
                submitLabel="Guardar cambios"
              />
            ) : (
              <>
                <div className="profile-fields">
                  <div className="form-field">
                    <dt>Nombre:</dt>
                    <dd id="name">{profile.name}</dd>
                  </div>
                  <div className="form-field">
                    <dt>Apellidos:</dt>
                    <dd id="surname">{profile.surname}</dd>
                  </div>
                  <div className="form-field">
                    <dt>Nombre de usuario:</dt>
                    <dd id="username">{profile.username}</dd>
                  </div>
                  <div className="form-field">
                    <dt>Dirección:</dt>
                    <dd id="address">{profile.address}</dd>
                  </div>
                  <div className="form-field">
                    <dt>Correo electrónico:</dt>
                    <dd id="email">{profile.email}</dd>
                  </div>
                </div>

                <div className="profile-actions">
                  <Button
                    name="edit-button"
                    type="button"
                    className="pcmod-button"
                    onClick={() => setIsEditing(true)}
                  >
                    <PencilSquare aria-hidden="true" />
                    <span>Editar perfil</span>
                  </Button>

                  <Button
                    name="delete-button"
                    type="button"
                    className="pcmod-danger-button"
                    onClick={() => setIsDeleteModalOpen(true)}
                  >
                    <Trash aria-hidden="true" />
                    <span>Borrar cuenta</span>
                  </Button>
                </div>
              </>
            )}
          </div>

          <div className="purchases-data">
            <div className="purchases-header">
              <div>
                <Cart aria-hidden="true" />
                <h2 id="purchases">Mis compras:</h2>
              </div>
            </div>

            {(profile.orders && profile.orders.length > 0) ? (
              <div className="orders-list">
                {profile.orders.map((order) => (
                  <OrderCard order={order} key={order.id} />
                ))}
              </div>
            ) : (
              <div className="empty-purchases">
                <CartX aria-hidden="true" />
                <p id="empty-purchases-text">No se han realizado compras todavía.</p>
              </div>
            )}
          </div>
        </div>
      </main>

      <Modal show={isDeleteModalOpen} onHide={() => setIsDeleteModalOpen(false)}>
        <Modal.Header closeButton>
          <Modal.Title>¿Está seguro de que desea borrar su cuenta?</Modal.Title>
        </Modal.Header>

        <Modal.Body>
          <p>
            Todos sus datos se perderán y no podrá recuperarlos. Esta acción no se puede deshacer.
          </p>
        </Modal.Body>

        <Modal.Footer>
          <Button className="btn-secondary" onClick={() => setIsDeleteModalOpen(false)}>
            <ArrowLeft aria-hidden="true" />
            Cancelar
          </Button>

          <Button className="pcmod-danger-button" onClick={handleDeleteAccount}>
            <Trash aria-hidden="true" />
            Eliminar cuenta
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
}