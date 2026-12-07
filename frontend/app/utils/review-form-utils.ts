/**
 * Form field values used when creating or updating a component review.
 *
 * @property {string} title Review headline or summary.
 * @property {string} message Detailed review body text.
 * @property {number} rating Numeric rating score for the component.
 */
export interface ReviewFormValues {
  title: string;
  message: string;
  rating: number;
}

/**
 * Extracts review fields from a {@link FormData} instance, defaulting missing text fields to `""`
 * and converting `rating` via `Number` (defaulting to `0`).
 *
 * @param formData Form data submitted by a review form.
 * @returns Populated {@link ReviewFormValues} object.
 */
export function getReviewFormValues(formData: FormData): ReviewFormValues {

  return {
    title: (formData.get("title") as string) ?? "",
    message: (formData.get("message") as string) ?? "",
    rating: Number((formData.get("rating") as string) ?? 0),
  };

}
