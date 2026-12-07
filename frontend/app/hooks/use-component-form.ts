import { useActionState, useEffect, useRef, useState } from "react";
import type { SubmitEvent } from "react";
import { getComponentTypes } from "~/services/components-service";
import { getComponentFormValues } from "~/utils/component-form-utils";
import type { ComponentFormValues } from "~/utils/component-form-utils";
import { validateImage, handleFormSubmit } from "~/utils/general-form-utils";

/**
 * Props for {@link useComponentForm}.
 *
 * @property {ComponentFormValues} initialState Initial values for the component form fields.
 * @property {(values: ComponentFormValues, image: File | null) => Promise<void>} submitAction Async callback invoked with parsed form values and the selected image file.
 * @property {string} defaultErrorMessage Fallback error message shown when `submitAction` throws a non-{@link Error} value.
 */
interface UseComponentFormProps {
  initialState: ComponentFormValues;
  submitAction: (
    values: ComponentFormValues,
    image: File | null
  ) => Promise<void>;
  defaultErrorMessage: string;
}

/**
 * Spanish display labels keyed by component type identifier.
 */
const componentTypeLabels: Record<string, string> = {
  CPU: "Procesador",
  GPU: "Tarjeta gráfica",
  RAM: "Memoria RAM",
  STORAGE: "Almacenamiento",
  MOTHERBOARD: "Placa base",
  PSU: "Fuente de alimentación",
  CASE: "Caja",
};

/**
 * Manages state, image validation, submission via `useActionState`, and component type loading
 * for component creation and edit forms.
 *
 * @param props Configuration props for initial values, submission handler, and fallback error text.
 * @returns Validation state, current error message, fetched component types, Spanish type labels,
 *          form ref, pending flag, and submit event handler.
 */
export function useComponentForm({ initialState, submitAction, defaultErrorMessage }: UseComponentFormProps) {
  const [wasValidated, setWasValidated] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [componentTypes, setComponentTypes] = useState<string[]>([]);

  const formRef = useRef<HTMLFormElement>(null);

  async function action(_prevState: ComponentFormValues, formData: FormData): Promise<ComponentFormValues> {
    const values = getComponentFormValues(formData);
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

  const [, formAction, isPending] = useActionState(
    action,
    initialState
  );

  useEffect(() => {
    async function loadComponentTypes() {
      try {
        const types = await getComponentTypes();
        setComponentTypes(types);
      } catch (error) {
        setErrorMessage(
          error instanceof Error
            ? error.message
            : "Error al cargar los tipos de componentes."
        );
      }
    }

    void loadComponentTypes();
  }, []);

  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    handleFormSubmit(event, formAction, setWasValidated);
  }

  return {
    wasValidated,
    errorMessage,
    componentTypes,
    componentTypeLabels,
    formRef,
    isPending,
    handleSubmit,
  };
}
