/**
 * Form field values used when creating or updating a user account.
 *
 * @property {string} name User first name.
 * @property {string} surname User last name.
 * @property {string} username Login username.
 * @property {string} address User postal or shipping address.
 * @property {string} email User email address.
 * @property {string} password Plain-text or updated user password.
 */
export interface UserFormValues {
  name: string;
  surname: string;
  username: string;
  address: string;
  email: string;
  password: string;
}

/**
 * Extracts user fields from a {@link FormData} instance, defaulting missing entries to `""`.
 *
 * @param formData Form data submitted by a user form.
 * @returns Populated {@link UserFormValues} object.
 */
export function getUserFormValues(formData: FormData): UserFormValues {

  return {
    name: (formData.get("name") as string) ?? "",
    surname: (formData.get("surname") as string) ?? "",
    username: (formData.get("username") as string) ?? "",
    address: (formData.get("address") as string) ?? "",
    email: (formData.get("email") as string) ?? "",
    password: (formData.get("password") as string) ?? "",
  };

}