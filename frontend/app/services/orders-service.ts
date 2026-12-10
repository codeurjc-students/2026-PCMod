import type OrderDTO from "~/dtos/OrderDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/orders";
const PAGE_SIZE = 10;

/**
 * Paginated order listing result returned by {@link getOrders}.
 *
 * @property {OrderDTO[]} items Order records on the requested page.
 * @property {boolean} hasNext `true` when additional pages exist after the current one (`!data.last`).
 */
export type OrdersPageResult = {
  items: OrderDTO[];
  hasNext: boolean;
};

/**
 * Fetches a single order by ID from `/api/v1/orders/{id}`.
 *
 * @param id Identifier of the order to retrieve.
 * @returns Promise resolving to the matching {@link OrderDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getOrder(id: number): Promise<OrderDTO> {
  return request<OrderDTO>(`${API_URL}/${id}`);
}

/**
 * Fetches a page of all orders from `/api/v1/orders/all` with a fixed page size of `10`,
 * returning empty items and `hasNext: false` if `data.content` is not an array.
 *
 * @param page Zero-based page index to fetch.
 * @returns Promise resolving to an {@link OrdersPageResult}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getOrders(page: number): Promise<OrdersPageResult> {
  const data = await request<any>(`${API_URL}/all?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}