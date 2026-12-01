import type OrderDTO from "~/dtos/OrderDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/orders";
const PAGE_SIZE = 10;

export type OrdersPageResult = {
  items: OrderDTO[];
  hasNext: boolean;
};

export async function getOrder(id: number): Promise<OrderDTO> {
  return request<OrderDTO>(`${API_URL}/${id}`);
}

export async function getOrders(page: number): Promise<OrdersPageResult> {
  const data = await request<any>(`${API_URL}/all?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}