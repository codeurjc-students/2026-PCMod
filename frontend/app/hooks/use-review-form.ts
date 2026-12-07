import { useActionState, useRef, useState } from "react";
import type { SubmitEvent } from "react";
import { getReviewFormValues } from "~/utils/review-form-utils";
import type { ReviewFormValues } from "~/utils/review-form-utils";
import { handleFormSubmit } from "~/utils/general-form-utils";

/**
 * Props for {@link useReviewForm}.
 *
 * @property {ReviewFormValues} initialState Initial values for the review form fields.
 * @property {(values: ReviewFormValues) => Promise<void>} submitAction Async callback invoked with parsed {@link ReviewFormValues} on submission.
 * @property {string} defaultErrorMessage Fallback error message shown when `submitAction` throws a non-{@link Error} value.
 */
interface UseReviewFormProps {
  initialState: ReviewFormValues;
  submitAction: (
    values: ReviewFormValues
  ) => Promise<void>;
  defaultErrorMessage: string;
}

/**
 * Manages validation state, error messages, and submission via `useActionState`
 * for review creation and edit forms.
 *
 * @param props Configuration props for initial values, submission handler, and fallback error text.
 * @returns Validation state, current error message, form ref, pending flag, and submit event handler.
 */
export function useReviewForm({ initialState, submitAction, defaultErrorMessage }: UseReviewFormProps) {
  const [wasValidated, setWasValidated] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const formRef = useRef<HTMLFormElement>(null);

  async function action(_prevState: ReviewFormValues, formData: FormData): Promise<ReviewFormValues> {
    const values = getReviewFormValues(formData);

    try {
      setErrorMessage("");
      await submitAction(values);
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
