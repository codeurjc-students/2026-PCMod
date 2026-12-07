import type ReviewDTO from "~/dtos/ReviewDTO";
import { request } from "~/services/http-service";

const API_URL = "/api/v1/components";
const PAGE_SIZE = 10;

/**
 * Paginated review listing result returned by {@link getReviews}.
 *
 * @property {ReviewDTO[]} items Review records on the requested page.
 * @property {boolean} hasNext `true` when additional pages exist after the current one (`!data.last`).
 */
export type ReviewsResult = {
  items: ReviewDTO[];
  hasNext: boolean;
};

/**
 * Fetches a page of reviews for a component from `/api/v1/components/{id}/reviews/`
 * with a fixed page size of `10`, returning empty items and `hasNext: false` if `data.content`
 * is not an array.
 *
 * @param id Identifier of the component whose reviews are fetched.
 * @param page Zero-based page index to fetch.
 * @returns Promise resolving to a {@link ReviewsResult}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function getReviews(id: number, page: number): Promise<ReviewsResult> {
  const data = await request<any>(`${API_URL}/${id}/reviews/?page=${page}&size=${PAGE_SIZE}`);

  if (Array.isArray(data?.content)) {
    return { items: data.content, hasNext: !data.last };
  }

  return { items: [], hasNext: false };
}

/**
 * Creates a new review for a component via `POST /api/v1/components/{id}/reviews/`.
 *
 * @param id Identifier of the component being reviewed.
 * @param title Review headline or summary.
 * @param message Detailed review text.
 * @param rating Numeric rating score for the component.
 * @returns Promise resolving to the created {@link ReviewDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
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

/**
 * Checks whether the current user has already submitted a review for a component
 * via `/api/v1/components/{id}/reviews/has-reviewed`.
 *
 * @param id Identifier of the component to check.
 * @returns Promise resolving to `true` if a review already exists for the user, `false` otherwise.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function hasUserReviewed(id: number): Promise<boolean> {
  return request<boolean>(`${API_URL}/${id}/reviews/has-reviewed`);
}

/**
 * Deletes a review for a component via `DELETE /api/v1/components/{id}/reviews/{reviewId}`.
 *
 * @param id Identifier of the component associated with the review.
 * @param reviewId Identifier of the review to delete.
 * @returns Promise that resolves when the review is deleted.
 * @throws {@link HttpError} When the HTTP request fails.
 */
export async function deleteReview(id: number, reviewId: number): Promise<void> {
  return request<void>(`${API_URL}/${id}/reviews/${reviewId}`, {
    method: "DELETE",
  });
}

/**
 * Updates an existing review for a component via `PUT /api/v1/components/{componentId}/reviews/{reviewId}`.
 *
 * @param componentId Identifier of the component associated with the review.
 * @param reviewId Identifier of the review to update.
 * @param title Updated review headline or summary.
 * @param message Updated review text.
 * @param rating Updated numeric rating score.
 * @returns Promise resolving to the updated {@link ReviewDTO}.
 * @throws {@link HttpError} When the HTTP request fails.
 */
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