import { BoxArrowInRight, ExclamationCircleFill } from "react-bootstrap-icons";
import { Link, useNavigate } from "react-router";
import { register, logIn, addImage } from "~/services/users-service";
import { useUserStore } from "~/stores/user-store";
import UserForm from "~/components/userForm";
import { useUserForm } from "~/hooks/use-user-form";
import type { UserFormValues } from "~/utils/user-form-utils";

export default function Register() {
  const userStore = useUserStore();
  const navigate = useNavigate();

  const initialState: UserFormValues = {
      name: "",
      surname: "",
      username: "",
      address: "",
      email: "",
      password: "",
  };

  const form = useUserForm({
    initialState,
    submitAction: async (values, image) => {
      const user = await register(values.name, values.surname, values.username, values.address, values.email, values.password);

      await logIn(user.email, values.password);

      if (image && image.size > 0) {
        await addImage(user.id, image);
      }

      await userStore.loadLoggedUser();
      await navigate("/");
    },
    defaultErrorMessage: "Hubo un error al completar el registro. Por favor, inténtalo de nuevo.",
  });

  return (
    <main className="main">
      <div className="container">
        <div className="register-form">
          <h3 id="register-title">Registro:</h3>
          {form.errorMessage && (
            <div className="error-message-text">
              <strong><ExclamationCircleFill /> Error:</strong>
              <p id="error-message" className="mb-0 mt-1">{form.errorMessage}</p>
            </div>
          )}

          <UserForm
            showPassword={true}
            onSubmit={form.handleSubmit}
            isPending={form.isPending}
            wasValidated={form.wasValidated}
            formRef={form.formRef}
            submitLabel="Registrarse"
          />

          <p>¿Ya tiene cuenta en PCMod?</p>
          <Link to="/login" id="login-link" className="link-text">
            <BoxArrowInRight className="me-2" />Haga click aquí para iniciar sesión con su cuenta.
          </Link>
        </div>
      </div>
    </main>
  );
}