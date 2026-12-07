import { startTransition } from "react";
import type { SubmitEvent } from "react";

/**
 * Validates an optional uploaded image file, allowing `null` or empty files (`size === 0`)
 * and checking that non-empty files use `image/jpeg`, `image/png`, or `image/webp` up to
 * `10 * 1024 * 1024` bytes (10 MiB).
 *
 * @param image Uploaded image file or `null`.
 * @returns Localized error message when invalid, or `null` when valid or omitted.
 */
export function validateImage(image: File | null): string | null {

  if (!image || image.size === 0) {
    return null;
  }

  const allowedImageTypes = [
    "image/jpeg",
    "image/png",
    "image/webp",
  ];

  const maxImageSize = 10 * 1024 * 1024;

  if (image.size > maxImageSize || !allowedImageTypes.includes(image.type)) {
    return "Hubo un error al subir la imagen. Solo se permiten imágenes JPEG, PNG y WebP.";
  }

  return null;
}

/**
 * Handles HTML form submission by preventing default navigation, marking the form as validated,
 * stopping event propagation when `checkValidity()` fails, and invoking `formAction` inside
 * `startTransition` with a new `FormData` instance when valid.
 *
 * @param event Form submit event from an `HTMLFormElement`.
 * @param formAction Action invoked with the serialized `FormData` when the form is valid.
 * @param setWasValidated State setter called with `true` once validation is triggered.
 */
export function handleFormSubmit(event: SubmitEvent<HTMLFormElement>, formAction: (formData: FormData) => void, setWasValidated: (value: boolean) => void) {

  event.preventDefault();

  const form = event.currentTarget;

  setWasValidated(true);

  if (!form.checkValidity()) {
    event.stopPropagation();
    return;
  }

  startTransition(() => {
    formAction(new FormData(form));
  });

}
