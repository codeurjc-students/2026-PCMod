import type { RefObject, SubmitEvent } from "react";
import { Button, FormControl, FormLabel } from "react-bootstrap";
import { ArrowLeft, Floppy } from "react-bootstrap-icons";
import { Link } from "react-router";
import type UserDTO from "~/dtos/UserDTO";

interface UserFormProps {
  user?: Partial<UserDTO>;
  showPassword?: boolean;
  onSubmit: (event: SubmitEvent<HTMLFormElement>) => void;
  onCancel?: () => void;
  isPending: boolean;
  wasValidated: boolean;
  formRef: RefObject<HTMLFormElement | null>;
  submitLabel?: string;
  onImageChange?: (file: File | null) => void;
}

export default function UserForm({
  user,
  showPassword = false,
  onSubmit,
  onCancel,
  isPending,
  wasValidated,
  formRef,
  submitLabel,
  onImageChange,
}: Readonly<UserFormProps>) {

  return (
    <form
      ref={formRef}
      onSubmit={onSubmit}
      className={`custom-register-form needs-validation ${wasValidated ? "was-validated" : ""}`}
      noValidate
    >
      <div className="form">
        <div className="form-field">
          <FormLabel htmlFor="name" className="required-label" id="name-title">Nombre:</FormLabel>
          <FormControl type="text" disabled={isPending} className="form-control" name="name" id="name" defaultValue={user?.name ?? ""} required />
          <div id="invalid-name" className="invalid-feedback">
            Por favor, ingrese un nombre válido.
          </div>
        </div>

        <div className="form-field">
          <FormLabel htmlFor="surname" className="required-label" id="surname-title">Apellido:</FormLabel>
          <FormControl type="text" disabled={isPending} className="form-control" name="surname" id="surname" defaultValue={user?.surname ?? ""} required />
          <div id="invalid-surname" className="invalid-feedback">
            Por favor, ingrese un apellido válido.
          </div>
        </div>

        <div className="form-field">
          <FormLabel htmlFor="username" className="required-label" id="username-title">Nombre de usuario:</FormLabel>
          <FormControl type="text" disabled={isPending} className="form-control" name="username" id="username" defaultValue={user?.username ?? ""} required />
          <div id="invalid-username" className="invalid-feedback">
            Por favor, ingrese un nombre de usuario válido.
          </div>
        </div>

        <div className="form-field">
          <FormLabel htmlFor="address" className="required-label" id="address-title">Dirección:</FormLabel>
          <FormControl type="text" disabled={isPending} className="form-control" name="address" id="address" defaultValue={user?.address ?? ""} required />
          <div id="invalid-address" className="invalid-feedback">
            Por favor, ingrese una dirección válida.
          </div>
        </div>

        <div className="form-field">
          <FormLabel htmlFor="email" className="required-label" id="email-title">Correo electrónico:</FormLabel>
          <FormControl type="email" disabled={isPending} className="form-control" name="email" id="email" placeholder="ejemplo@correo.com" defaultValue={user?.email ?? ""} required />
          <div id="invalid-email" className="invalid-feedback">
            Por favor, ingrese un correo electrónico válido.
          </div>
        </div>

        {showPassword && (
          <div className="form-field">
            <FormLabel htmlFor="password" className={!user ? "required-label" : undefined} id="password-title">Contraseña:</FormLabel>
            <FormControl type="password" disabled={isPending} className="form-control" name="password" id="password" placeholder="********" minLength={8} maxLength={20} required={!user} />
            <div id="invalid-password" className="invalid-feedback">
              Por favor, ingrese una contraseña válida.
            </div>
          </div>
        )}

        <div className="form-field">
          <FormLabel htmlFor="image" id="image-title">Imagen de perfil:</FormLabel>
          <FormControl
            type="file"
            disabled={isPending}
            className="form-control"
            name="image"
            id="image"
            accept=".png,.jpg,.jpeg,.webp"
            onChange={(e) => {
              const input = e.target as HTMLInputElement;
              onImageChange?.(input.files?.[0] ?? null);
            }}
          />
          <div id="invalid-image" className="invalid-feedback">
            Por favor, seleccione un archivo de imagen válido.
          </div>
        </div>

      </div>

      {onCancel ? (
        <Button type="button" id="cancel-user-button" name="cancel-user-button" className="pcmod-danger-button" onClick={onCancel} disabled={isPending}>
          <ArrowLeft />
          <span className="me-2">Cancelar</span>
        </Button>
      ) : (
        <Link to="/" id="cancel-user-button" className="pcmod-danger-button">
          <ArrowLeft />
          <span className="me-2">Cancelar</span>
        </Link>
      )}

      <Button type="submit" id="save-user-button" name="save-user-button" className="pcmod-button" disabled={isPending}>
        <Floppy />
        <span className="me-2">{submitLabel}</span>
      </Button>
    </form>
  );
}