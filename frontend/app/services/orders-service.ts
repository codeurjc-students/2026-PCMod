import type OrderDTO from "~/dtos/OrderDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/orders";

export async function getOrder(id: number): Promise<OrderDTO> {
  return request<OrderDTO>(`${API_URL}/${id}`);
}