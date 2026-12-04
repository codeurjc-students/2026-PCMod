import { useState } from "react";
import type UserDTO from "~/dtos/UserDTO";
import { Button, Image, Modal } from "react-bootstrap";
import { ArrowLeft, ExclamationCircleFill, PencilSquare, Trash } from "react-bootstrap-icons";
import { addImage, deleteUser, updateUser } from "~/services/users-service";
import { useRevalidator } from "react-router";
import UserForm from "~/components/userForm";
import { useUserForm } from "~/hooks/use-user-form";
import type { UserFormValues } from "~/utils/user-form-utils";

export default function UserCard({ user }: Readonly<{ user: UserDTO }>) {
  const revalidator = useRevalidator();
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [imageVersion, setImageVersion] = useState(Date.now());

  const initialState: UserFormValues = {
    name: user.name ?? "",
    surname: user.surname ?? "",
    username: user.username ?? "",
    address: user.address ?? "",
    email: user.email ?? "",
    password: "",
  };

  const form = useUserForm({
    initialState,
    submitAction: async (values, image) => {
      const updatedUser = await updateUser(user.id, values.name, values.surname, values.username, values.address, values.email, values.password);

      if (image && image.size > 0) {
        await addImage(updatedUser.id, image);
        setImageVersion(Date.now());
      }

      setIsEditModalOpen(false);
      await revalidator.revalidate();
    },
    defaultErrorMessage: "Hubo un error al completar la actualización. Por favor, inténtalo de nuevo.",
  });

  async function handleDeleteUser(id: number) {
    try {
      await deleteUser(id);
      setIsDeleteModalOpen(false);
      await revalidator.revalidate();
    } catch (error) {
      console.error(error);
    }
  }

  return (
    <>
      <div className="user-card">
        <div className="user-image">
          <Image
            src={`/api/v1/users/${user.id}/image?v=${imageVersion}`}
            width="65"
            height="65"
            alt="userImage"
            className="rounded-circle"
          />
        </div>
        <div className="user-information">
          <h3 id={`user-${user.id}-title`}>Usuario #{user.id}: {user.name} {user.surname}</h3>
          <h4 id={`user-${user.id}-username-email`}>{user.username} | {user.email}</h4>
          <h4 id={`user-${user.id}-address`}>{user.address}</h4>
        </div>
        <div className="user-actions">
          <Button id={`user-${user.id}-update-button`} aria-label={`update-user-${user.username}`} className="pcmod-button" onClick={() => setIsEditModalOpen(true)}>
            <PencilSquare />
          </Button>
          <Button id={`user-${user.id}-delete-button`} aria-label={`delete-user-${user.username}`} className="pcmod-danger-button" onClick={() => setIsDeleteModalOpen(true)}>
            <Trash />
          </Button>
        </div>
      </div>

      <Modal show={isEditModalOpen} onHide={() => setIsEditModalOpen(false)} centered>
        <Modal.Header closeButton>
          <Modal.Title>Editar usuario #{user.id}:</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {form.errorMessage && (
            <div className="error-message-text mb-3">
              <strong><ExclamationCircleFill /> Error:</strong>
              <p id="error-message" className="mb-0 mt-1">{form.errorMessage}</p>
            </div>
          )}
          <UserForm
            key={`${user.id}-${isEditModalOpen}`}
            user={user}
            onSubmit={form.handleSubmit}
            onCancel={() => setIsEditModalOpen(false)}
            isPending={form.isPending}
            wasValidated={form.wasValidated}
            formRef={form.formRef}
            submitLabel="Guardar cambios"
          />
        </Modal.Body>
      </Modal>

      <Modal show={isDeleteModalOpen} onHide={() => setIsDeleteModalOpen(false)}>
        <Modal.Header closeButton>
          <Modal.Title>¿Está seguro de que desea borrar la cuenta de @{user.username}?</Modal.Title>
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
          <Button className="pcmod-danger-button" onClick={() => handleDeleteUser(user.id)}>
            <Trash aria-hidden="true" />
            Eliminar cuenta
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
}