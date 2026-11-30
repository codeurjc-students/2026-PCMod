import type ReviewDTO from "~/dtos/ReviewDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/components";
const PAGE_SIZE = 10;

export type ReviewsResult = {
  items: ReviewDTO[];
  hasNext: boolean;
};

export async function getReviews(id: number, page: number): Promise<ReviewsResult> {
  const data = await request<any>(`${API_URL}/${id}/reviews/?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}

export async function createReview(id: number, title: string, message: string, rating: number): Promise<ReviewDTO> {
  return request<ReviewDTO>(`${API_URL}/${id}/reviews/`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      title,
      message,
      rating,
    }),
  });
}

export async function hasUserReviewed(id: number): Promise<boolean> {
  return request<boolean>(`${API_URL}/${id}/reviews/has-reviewed`);
}

export async function deleteReview(id: number, reviewId: number): Promise<void> {
  return request<void>(`${API_URL}/${id}/reviews/${reviewId}`, {
    method: "DELETE",
  });
}

export async function updateReview(componentId: number, reviewId: number, title: string, message: string, rating: number): Promise<ReviewDTO> {
  return request<ReviewDTO>(`${API_URL}/${componentId}/reviews/${reviewId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      title,
      message,
      rating,
    }),
  });
}