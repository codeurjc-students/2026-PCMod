import { useActionState, useRef, useState } from "react";
import type { SubmitEvent } from "react";
import { getUserFormValues, type UserFormValues } from "~/utils/user-form-utils";
import { handleFormSubmit, validateImage } from "~/utils/general-form-utils";

interface UseUserFormOptions {
  initialState: UserFormValues;
  submitAction: (
    values: UserFormValues,
    image: File | null
  ) => Promise<void>;
  defaultErrorMessage: string;
}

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
