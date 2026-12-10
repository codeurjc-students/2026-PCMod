/**
 * Custom error representing a non-OK HTTP response.
 *
 * @property {number} status HTTP status code returned by the response.
 */
export class HttpError extends Error {
  status: number;

  /**
   * Creates a new {@link HttpError} instance.
   *
   * @param status HTTP status code associated with the error.
   * @param message Optional error message; defaults to `HTTP <status>`.
   */
  constructor(status: number, message?: string) {
    super(message ?? `HTTP ${status}`);
    this.name = "HttpError";
    this.status = status;
  }
}

/**
 * Extracts a numeric `status` property from an error value when present.
 *
 * @param error Thrown or caught error value.
 * @returns Numeric status code from `error.status`, or `500` if unavailable.
 */
export function extractErrorStatus(error: unknown): number {
  if (typeof error === "object" && error !== null && "status" in error && typeof (error as { status: unknown }).status === "number") {
    return (error as { status: number }).status;
  }

  return 500;
}

/**
 * Resolves the application base URL from `window.location.origin`, falling back to
 * `"https://localhost:443"` when running without a browser origin.
 *
 * @returns Resolved base URL string.
 */
function getBaseUrl(): string {
  const baseUrl =
    typeof window !== "undefined" && window.location.origin
      ? window.location.origin
      : "https://localhost:443";

  return baseUrl;
}

/**
 * Sends an HTTP request with `credentials: "include"` and parses the response body as JSON,
 * returning `undefined` when the response body is empty.
 *
 * @template T Expected parsed JSON response type.
 * @param url Request path or URL resolved against {@link getBaseUrl}.
 * @param options Optional `fetch` configuration overrides.
 * @returns Promise resolving to the parsed response payload of type `T`, or `undefined` if empty.
 * @throws {@link HttpError} When `res.ok` is `false`, using `res.status` and `error.message` if present in the JSON error body.
 */
export async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const completeUrl = new URL(url, getBaseUrl());
  const res = await fetch(completeUrl.toString(), {
    ...options,
    credentials: "include"
  });

  if (!res.ok) {
    let message: string | undefined;

    try {
      const error = await res.json();
      message = typeof error.message === "string"
        ? error.message
        : undefined;
    } catch {
    }

    throw new HttpError(res.status, message);
  }

  const text = await res.text();

  if (!text) {
    return undefined as T;
  }

  return JSON.parse(text) as T;
}