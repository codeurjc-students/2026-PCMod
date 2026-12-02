import type UserDTO from "~/dtos/UserDTO";
import { Button, Image, Modal } from "react-bootstrap";
import { ArrowLeft, Trash } from "react-bootstrap-icons";
import { deleteUser } from "~/services/users-service";
import { useRevalidator } from "react-router";
import { useState } from "react";

export default function UserCard({ user }: Readonly<{ user: UserDTO }>) {

  const revalidator = useRevalidator();
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);

  async function handleDeleteUser(id: number) {
    try {
      await deleteUser(id);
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
            src={`/api/v1/users/${user.id}/image`}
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
          <Button id={`user-${user.id}-delete-button`} className="pcmod-danger-button" onClick={() => setIsDeleteModalOpen(true)}>
            <Trash />
          </Button>
        </div>
      </div>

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