import { Button, Modal } from "react-bootstrap";
import { ArrowLeft, Trash } from "react-bootstrap-icons";

interface ConfirmDeleteModalProps {
  show: boolean;
  title: string;
  description: string;
  confirmLabel: string;
  onCancel: () => void;
  onConfirm: () => void;
}

export default function ConfirmDeleteModal({
  show,
  title,
  description,
  confirmLabel,
  onCancel,
  onConfirm,
}: Readonly<ConfirmDeleteModalProps>) {
  return (
    <Modal show={show} onHide={onCancel}>
      <Modal.Header closeButton>
        <Modal.Title>{title}</Modal. Title>
      </Modal.Header>
      <Modal.Body>
        <p>{description}</p>
      </Modal.Body>
      <Modal.Footer>
        <Button className="btn-secondary" onClick={onCancel}>
          <ArrowLeft aria-hidden="true" />
          Cancelar
        </Button>
        <Button className="pcmod-danger-button" onClick={onConfirm}>
          <Trash aria-hidden="true" />
          {confirmLabel}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}