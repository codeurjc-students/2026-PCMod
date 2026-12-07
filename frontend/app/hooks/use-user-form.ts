import { useActionState, useRef, useState } from "react";
import type { SubmitEvent } from "react";
import { getUserFormValues, type UserFormValues } from "~/utils/user-form-utils";
import { handleFormSubmit, validateImage } from "~/utils/general-form-utils";

/**
 * Props for {@link useUserForm}.
 *
 * @property {UserFormValues} initialState Initial values for the user form fields.
 * @property {(values: UserFormValues, image: File | null) => Promise<void>} submitAction Async callback invoked with parsed user values and the selected profile image file.
 * @property {string} defaultErrorMessage Fallback error message shown when `submitAction` throws a non-{@link Error} value.
 */
interface UseUserFormOptions {
  initialState: UserFormValues;
  submitAction: (
    values: UserFormValues,
    image: File | null
  ) => Promise<void>;
  defaultErrorMessage: string;
}

/**
 * Manages validation state, profile image validation, error messages, and form submission
 * via `useActionState` for user creation and edit forms.
 *
 * @param options Configuration options for initial values, submission handler, and fallback error text.
 * @returns Validation state, current error message, form ref, pending flag, and submit event handler.
 */
export function useUserForm({ initialState, submitAction, defaultErrorMessage }: UseUserFormOptions) {
  const [wasValidated, setWasValidated] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const formRef = useRef<HTMLFormElement>(null);

  async function action(_prevState: UserFormValues, formData: FormData): Promise<UserFormValues> {
    const values = getUserFormValues(formData);
    const image = formData.get("image") as File | null;

    const imageError = validateImage(image);
    
    if (imageError) {
      setErrorMessage(imageError);
      return values;
    }

    try {
      setErrorMessage("");
      await submitAction(values, image);
    } catch (error) {
      console.error(error);
      setErrorMessage(
        error instanceof Error 
          ? error.message 
          : defaultErrorMessage
      );
    }

    return values;
  }

  const [, formAction, isPending] = useActionState(action, initialState);

  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    handleFormSubmit(event, formAction, setWasValidated);
  }

  return {
    wasValidated,
    errorMessage,
    formRef,
    isPending,
    handleSubmit,
  };
}
