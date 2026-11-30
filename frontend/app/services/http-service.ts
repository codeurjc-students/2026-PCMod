export class HttpError extends Error {
  status: number;

  constructor(status: number, message?: string) {
    super(message ?? `HTTP ${status}`);
    this.name = "HttpError";
    this.status = status;
  }
}

export function extractErrorStatus(error: unknown): number {
  if (typeof error === "object" && error !== null && "status" in error && typeof (error as { status: unknown }).status === "number") {
    return (error as { status: number }).status;
  }

  return 500;
}

function getBaseUrl(): string {
  const baseUrl =
    typeof window !== "undefined" && window.location.origin
      ? window.location.origin
      : "https://localhost:443";

  return baseUrl;
}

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