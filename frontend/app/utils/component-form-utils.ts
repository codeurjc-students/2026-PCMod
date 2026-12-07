/**
 * Form field values used when creating or updating a hardware component.
 *
 * @property {string} name Component display name.
 * @property {string} description Component specification or marketing description.
 * @property {string} type Component category key.
 * @property {string} brand Manufacturer or brand name.
 * @property {number} price Component unit price.
 * @property {number} stock Available inventory quantity.
 */
export interface ComponentFormValues {
  name: string;
  description: string;
  type: string;
  brand: string;
  price: number;
  stock: number;
}

/**
 * Extracts component fields from a `FormData` instance, defaulting missing string fields to `""`
 * and converting `price` and `stock` via `Number` (defaulting to `0`).
 *
 * @param formData Form data submitted by a component form.
 * @returns Populated `ComponentFormValues` object.
 */
export function getComponentFormValues(formData: FormData): ComponentFormValues {

  return {
    name: (formData.get("name") as string) ?? "",
    description: (formData.get("description") as string) ?? "",
    type: (formData.get("type") as string) ?? "",
    brand: (formData.get("brand") as string) ?? "",
    price: Number((formData.get("price") as string) ?? 0.00),
    stock: Number((formData.get("stock") as string) ?? 0),
  };

}
